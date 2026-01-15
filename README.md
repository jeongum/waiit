# 🛡️ WAIIT - AI 기반 스미싱 탐지 서비스

<p align="center">
  <img src="fe/public/waiit-logo.png" alt="WAIIT Logo" width="200" />
</p>

<p align="center">
  <strong>문자 사기, 피싱 문자, 보이스피싱을 AI로 실시간 분석하고 예방하세요.</strong>
</p>

<p align="center">
  <a href="https://waiit.me/">🌐 서비스 바로가기</a>
</p>

---

## 📖 소개

**WAIIT**은 AI 기반 스미싱(Smishing) 탐지 서비스입니다.

WAIIT은 의심스러운 문자 메시지를 분석하여 스미싱 여부를 판단하고, 사용자를 금융 사기로부터 보호합니다.

### ✨ 주요 기능

- 🔍 **벡터 유사도 기반 스미싱 탐지** - 문자 메시지를 벡터로 임베딩하여 기존 스미싱 데이터와 유사도 측정
- 🗃️ **벡터 DB 활용** - Elasticsearch 벡터 검색으로 유사한 스미싱 패턴을 빠르게 탐색
- 📊 **유사도 점수 제공** - 기존 스미싱 문자와의 유사도를 직관적으로 표시
- 🆓 **무료 서비스** - 기본 스미싱 탐지 기능 무료 제공

---

## 🏗️ 프로젝트 구조

```
waiit-public/
├── fe/                 # 프론트엔드 (React + Vite)
├── noun/               # 백엔드 API 서버 (Kotlin + Spring Boot)
├── determiner/         # AI 분석 서버 (Python + Flask)
├── docker-compose.yml  # Docker 컨테이너 오케스트레이션
└── Dockerfile
```

### 기술 스택

| 구분 | 기술 |
|------|------|
| **Frontend** | React 19, Vite 7, TailwindCSS 4 |
| **Backend** | Kotlin, Spring Boot 3.4, JPA, Redis |
| **AI/ML** | Python, Flask, OpenAI Embedding API |
| **Vector DB** | Elasticsearch (벡터 유사도 검색) |
| **Infra** | Docker, Docker Compose |

---

## 🚀 시작하기

### 사전 요구사항

- Docker & Docker Compose
- Node.js 18+
- JDK 17+
- Python 3.10+

### 설치 및 실행

#### 1. Docker Compose로 전체 서비스 실행

```bash
docker-compose up -d
```

#### 2. 개별 서비스 실행

**Frontend**
```bash
cd fe
npm install
npm run dev
```

**Backend (noun)**
```bash
cd noun
./gradlew bootRun
```

**AI Determiner**
```bash
cd determiner
pip install -r requirements.txt
python app.py
```

---

## 📁 각 서비스 상세

### 📱 Frontend (`/fe`)

React 기반 SPA로 구현된 사용자 인터페이스입니다.

```bash
cd fe
npm install       # 의존성 설치
npm run dev       # 개발 서버 실행
npm run build     # 프로덕션 빌드
npm run preview   # 빌드 미리보기
```

### ⚙️ Backend API (`/noun`)

Kotlin + Spring Boot 기반의 REST API 서버입니다.

```bash
cd noun
./gradlew bootRun                    # 개발 서버 실행
./gradlew build                      # 빌드
./gradlew bootRun --args='--spring.profiles.active=local'  # 로컬 프로파일
```

### 🤖 AI Determiner (`/determiner`)

Python + Flask 기반의 AI 분석 서버입니다.

**동작 원리:**
1. 입력된 문자 메시지를 OpenAI Embedding API로 벡터화
2. Elasticsearch 벡터 DB에서 유사한 스미싱 문자 검색
3. 코사인 유사도 기반으로 스미싱 위험도 산출

```bash
cd determiner
pip install -r requirements.txt
python app.py
```

---

## 🔧 환경 설정

### 환경 변수

각 서비스별 환경 변수 설정이 필요합니다:

| 서비스 | 설정 파일 |
|--------|-----------|
| noun | `noun/src/main/resources/application-local.yml` |
| determiner | `.env` 파일 생성 필요 |


---

## 📞 문의

- 🌐 웹사이트: [https://waiit.me](https://waiit.me/)
- 📧 개발자 이메일: doteloper@gmail.com

---

<p align="center">
  Made with ❤️ by WAIIT 
</p>
