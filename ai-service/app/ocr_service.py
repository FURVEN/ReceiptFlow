from app.schemas import ReceiptExtraction


def extract_from_image_url(image_url: str) -> ReceiptExtraction:
    """Placeholder for CLOVA OCR integration."""
    return ReceiptExtraction(
        merchant_name=None,
        total_amount=None,
        transaction_date=None,
        raw_payload={
            "status": "not_implemented",
            "message": "CLOVA OCR integration pending",
            "image_url": image_url,
        },
    )
