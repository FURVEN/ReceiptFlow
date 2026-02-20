from datetime import date
from typing import Any, Optional

from pydantic import BaseModel


class OcrRequest(BaseModel):
    image_url: str


class ReceiptExtraction(BaseModel):
    merchant_name: Optional[str] = None
    total_amount: Optional[float] = None
    transaction_date: Optional[date] = None
    raw_payload: Optional[dict[str, Any]] = None


class TaskResponse(BaseModel):
    task_id: str


class TaskStatus(BaseModel):
    task_id: str
    status: str
    result: Optional[ReceiptExtraction] = None
