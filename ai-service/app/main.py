from fastapi import FastAPI

from app.schemas import OcrRequest, TaskResponse, TaskStatus
from app.tasks import extract_receipt

app = FastAPI(title="ReceiptFlow AI Service", version="0.1.0")


@app.get("/health")
def health() -> dict:
    return {"status": "ok"}


@app.post("/ocr", response_model=TaskResponse)
def submit_ocr(request: OcrRequest) -> TaskResponse:
    task = extract_receipt.delay(request.image_url)
    return TaskResponse(task_id=task.id)


@app.get("/ocr/{task_id}", response_model=TaskStatus)
def get_ocr_status(task_id: str) -> TaskStatus:
    async_result = extract_receipt.AsyncResult(task_id)
    status = async_result.status
    result_payload = async_result.result if async_result.successful() else None
    return TaskStatus(task_id=task_id, status=status, result=result_payload)
