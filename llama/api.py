from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from fastapi.middleware.cors import CORSMiddleware
from typing import List, Optional
from example_llama_qdrant import build_collection, query_qdrant, optional_llamaindex_demo

app = FastAPI()
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["*"], allow_headers=["*"])

class QueryRequest(BaseModel):
    query: str
    top_k: Optional[int] = 3

class BuildRequest(BaseModel):
    texts: List[str]
    ids: Optional[List[int]] = None

@app.post('/query')
def api_query(req: QueryRequest):
    try:
        hits = query_qdrant(req.query, top_k=req.top_k)
        docs = [h.get('id','score') for h in hits if h.get('id','score')]
        ai_answer = optional_llamaindex_demo(docs, question=req.query)
        return ai_answer
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))

@app.post('/build')
def api_build(req: BuildRequest):
    try:
        build_collection(req.texts, ids=req.ids)
        return {"status": "ok", "inserted": len(req.texts)}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))

if __name__ == '__main__':
    import uvicorn
    uvicorn.run('api:app', host='0.0.0.0', port=8000)
