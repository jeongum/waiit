import os

from elasticsearch import Elasticsearch

es_host = os.getenv("ES_HOST")
es = Elasticsearch(es_host)  # Alternatively use `api_key` instead of `basic_auth`


def search_similarity(user_embedding):
    similar_docs = es.search(
        index='phishing-vector-index',
        body={
            "query": {
                "script_score": {
                    "query": {"match_all": {}},
                    "script": {
                        "source": "cosineSimilarity(params.query_vector, 'content_vector') + 1.0",
                        "params": {"query_vector": user_embedding}
                    }
                }
            },
            "_source": ["content"],
            "size": 10
        }
    )

    # 각 결과의 _score를 합산
    total_similarity = 0.0
    hits = similar_docs['hits']['hits']

    for hit in hits:
        cosine_similarity_score = hit['_score'] - 1.0
        similarity_percentage = cosine_similarity_score * 100
        total_similarity += similarity_percentage

    # 전체 유사도 계산
    average_similarity = total_similarity / len(hits) if hits else 0
    max_similarity = (similar_docs['hits']['max_score'] - 1.0) * 100

    return average_similarity, max_similarity


def index_document(content, embedding):
    es.index(
        index='phishing-vector-index',
        body={
            'content': content,
            'content_vector': embedding,
        }
    )


def create_index():
    index_mapping = {
        "properties": {
            "content": {
                "type": "text",
            },
            "content_vector": {
                "type": "dense_vector",
                "dims": 1536,
                "index": "true",
                "similarity": "cosine"
            }
        }
    }
    es.indices.create(index="phishing-vector-index", mappings=index_mapping)
