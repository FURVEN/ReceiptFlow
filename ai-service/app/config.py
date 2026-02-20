from pydantic import BaseModel


class Settings(BaseModel):
    redis_url: str = "redis://localhost:6379/0"
    clova_ocr_api_url: str = "https://clova-ocr-api.example"
    clova_ocr_secret: str = "CHANGE_ME"


settings = Settings()
