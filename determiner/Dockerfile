# 1. 경량화된 Python 3.9 Alpine 기반 이미지 사용
FROM python:3.9-alpine

# 2. 작업 디렉토리 생성 및 설정
WORKDIR /app

# 3. 필요한 시스템 패키지 설치 (Alpine 환경)
RUN apk add --no-cache gcc musl-dev libffi-dev

# 4. 의존성 파일을 컨테이너로 복사
COPY requirements.txt .

# 5. 가상환경 생성 및 패키지 설치
RUN python -m venv venv && \
    . venv/bin/activate && \
    pip install --no-cache-dir --upgrade pip && \
    pip install --no-cache-dir -r requirements.txt

# 6. 애플리케이션 소스 코드 복사
COPY . .

# 7. 컨테이너에서 Flask 실행 포트 설정
EXPOSE 5000

# 8. 실행 명령어 설정 (Gunicorn 사용)
CMD ["sh", "-c", ". venv/bin/activate && gunicorn app:app --bind [::]:${PORT-3000}"]