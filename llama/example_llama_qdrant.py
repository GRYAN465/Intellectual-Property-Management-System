import os
import mysql.connector
os.environ["TOKENIZERS_PARALLELISM"] = "false"
from openai import OpenAI
import json
import numpy as np
from typing import List
from sentence_transformers import SentenceTransformer
from qdrant_client import QdrantClient
from qdrant_client.http.models import VectorParams, Distance, PointStruct

COLLECTION = os.environ.get("QDRANT_COLLECTION", "llamaindex_demo")
QDRANT_URL = os.environ.get("QDRANT_URL", "http://localhost:6333")

def build_collection(texts: List[str], ids=None):
    model_path = "models--sentence-transformers--all-MiniLM-L6-v2/snapshots/c9745ed1d9f207416be6d2e6f8de32d1f16199bf"
    if model_path:
        os.environ["TRANSFORMERS_OFFLINE"] = "1"
        model = SentenceTransformer(model_path)
    else:
        model = SentenceTransformer("sentence-transformers/all-MiniLM-L6-v2")
    client = QdrantClient(url=QDRANT_URL, check_compatibility=False)
    vec_size = model.get_sentence_embedding_dimension()
    client.delete_collection(collection_name=COLLECTION)
    client.create_collection(collection_name=COLLECTION,
                             vectors_config=VectorParams(size=vec_size, distance=Distance.COSINE))
    if ids is None:
        ids = list(range(len(texts)))
    embeddings = model.encode(texts, show_progress_bar=True, convert_to_numpy=True)
    norms = np.linalg.norm(embeddings, axis=1, keepdims=True)
    embeddings = embeddings / (norms + 1e-12)
    points = [PointStruct(id=int(id_), vector=emb.tolist(), payload={"text": t}) for id_, t, emb in zip(ids, texts, embeddings)]
    client.upsert(collection_name=COLLECTION, points=points)
    print(f"Upserted {len(points)} points into Qdrant collection '{COLLECTION}'.")


def query_qdrant(query: str, top_k=3, model_name="all-MiniLM-L6-v2"):
    model_path = "models--sentence-transformers--all-MiniLM-L6-v2/snapshots/c9745ed1d9f207416be6d2e6f8de32d1f16199bf"
    if model_path:
        os.environ["TRANSFORMERS_OFFLINE"] = "1"
        model = SentenceTransformer(model_path)
    else:
        model = SentenceTransformer(model_name)
    q_vec = model.encode([query], convert_to_numpy=True)[0]
    q_vec = q_vec / (np.linalg.norm(q_vec) + 1e-12)
    q_vec = q_vec.tolist()
    client = QdrantClient(url=QDRANT_URL)
    resp = client.query_points(collection_name=COLLECTION, query=q_vec, limit=top_k)
    hits = resp.points if resp is not None and hasattr(resp, "points") else []
    result = []
    for h in hits:
        result.append({"id": h.id, "score": getattr(h, "score", None)})
    return result


def optional_llamaindex_demo(docs_texts: List[str], question="哪一个文件最符合关键词描述?"):
    try:
        api_url = "https://dashscope.aliyuncs.com/compatible-mode/v1"
        api_key = "sk-145c07b0026746bab18921966a0607ff"
        if api_url:
            try:
                client = OpenAI(
                    base_url= api_url,
                    api_key = api_key
                )
                response = client.chat.completions.create(
                    model="qwen-flash",
                    messages=[
                        {"role": "system","content":"我会给你一些分数和id，它们指向不同的文件，分数的值越大，说明与关键词的关联越大，"
                                                    "不需要进行过多分析，告知哪一个文件最好即可，给出http://localhost:8080/patent/detail/id的网址"},
                        {"role": "user","content": f"Documents:{json.dumps(docs_texts)}\nQuestion: {question}"}
                    ],
                    extra_body={"reasoning": {"enabled": True}}
                )
                response = response.choices[0].message.content
                print("Custom API response:", response)
                return response
            except Exception as e:
                print("Custom API call failed, falling back to llama_index (if available):", str(e))
        # Fallback: use llama_index locally if installed
        from llama_index.core import Document, GPTVectorStoreIndex
        docs = [Document(text=t) for t in docs_texts]
        index = GPTVectorStoreIndex.from_documents(docs)
        response = index.as_query_engine().query(question)
        return str(response)
    except Exception as e:
        return f"Error generating answer: {str(e)}"


def main():
    mysql_host = "127.0.0.1"
    mysql_user = "dev"
    mysql_password = "12345"
    mysql_db = "devdatabase"
    query = os.environ.get("MYSQL_QUERY", "SELECT ip_id, doc_url FROM ip_document WHERE doc_url IS NOT NULL")

    texts = []
    ids = []
    if mysql_host and mysql_user and mysql_db:
        try:
            conn = mysql.connector.connect(host=mysql_host, user=mysql_user, password=mysql_password, database=mysql_db)
            cur = conn.cursor()
            cur.execute(query)
            rows = cur.fetchall()
            cur.close()
            conn.close()
            for row in rows:
                ip_id, path = row[0], row[1]
                if not path or not os.path.exists(path):
                    print(f"skip missing: {path}")
                    continue
                try:
                    if path.lower().endswith(".docx"):
                        from docx import Document
                        text = "\n".join(p.text for p in Document(path).paragraphs)
                    elif path.lower().endswith(".doc"):
                        import subprocess
                        text = subprocess.check_output(["antiword", path], text=True)
                    else:
                        with open(path, "r", encoding="utf-8") as f:
                            text = f.read()
                except Exception:
                    print(f"skip unreadable: {path}")
                    continue
                if not text.strip():
                    continue
                ids.append(int(ip_id))
                texts.append(text)
        except Exception as e:
            print("Failed to read from MySQL, falling back to sample texts:", str(e))

    if not texts:
        texts = [
            "LlamaIndex is a project for building indexes over documents to enable LLM retrieval.",
            "Qdrant is a vector database that stores embeddings and enables similarity search.",
            "This example shows how to compute embeddings, store them in Qdrant and query them."
        ]
        ids = None

    build_collection(texts, ids=ids)
    search_keyword = os.environ.get("SEARCH_KEYWORD") or input("Enter search keyword: ").strip()
    if not search_keyword:
        print("No search keyword provided; exiting.")
        return
    hits = query_qdrant(search_keyword, top_k=10)
    if not hits:
        print("No matches found.")
    for h in hits:
        score = h.get('score')
        if score is not None:
            print(f"Score: {score:.4f} ID: {h['id']}")
        else:
            print(f"ID: {h['id']}")


if __name__ == "__main__":
    main()
