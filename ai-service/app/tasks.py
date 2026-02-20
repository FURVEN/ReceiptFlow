from app.celery_app import celery_app
from app.ocr_service import extract_from_image_url
from app.schemas import ReceiptExtraction


@celery_app.task(name="receiptflow_ai.extract_receipt")
def extract_receipt(image_url: str) -> dict:
    extraction: ReceiptExtraction = extract_from_image_url(image_url)
    return extraction.model_dump()
