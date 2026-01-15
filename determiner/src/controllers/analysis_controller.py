from flask import Blueprint, request, jsonify

from src.services.es_service import search_similarity, index_document
from src.services.openai_service import get_embedding

analysis = Blueprint("analysis", __name__)


@analysis.route('/calculate', methods=['POST'])
def calculate_percentage():
    user_message = request.json['user_message']

    # 챗봇 로직 호출
    user_embedding = get_embedding(user_message)

    # Elasticsearch에서 유사한 문서 검색
    avg_similarity, max_similarity = search_similarity(user_embedding)

    return jsonify({"avg_similarity": avg_similarity, "max_similarity": max_similarity})


@analysis.route('/case', methods=['POST'])
def store_knowledge():
    text = request.json['text']

    # 임베딩 생성
    embedding = get_embedding(text)
    # 임베딩 저장
    index_document(text, embedding)

    return jsonify({"result": "OK"})