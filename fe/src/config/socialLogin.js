// 소셜 로그인 설정
// 실제 서비스 시 환경 변수로 관리하세요

export const SOCIAL_CONFIG = {
  naver: {
    clientId: 'YOUR_NAVER_CLIENT_ID', // 네이버 개발자 센터에서 발급받은 Client ID
    redirectUri: import.meta.env.VITE_NAVER_REDIRECT_URI || 'http://localhost:5173/oauth/callback/naver',
    state: Math.random().toString(36).substring(7), // CSRF 방지용 state
  },
  kakao: {
    clientId: 'YOUR_KAKAO_CLIENT_ID', // 카카오 개발자 센터에서 발급받은 REST API 키
    redirectUri: import.meta.env.VITE_KAKAO_REDIRECT_URI || 'http://localhost:5173/oauth/callback/kakao',
  },
};

export const BACKEND_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';

// 네이버 로그인 URL 생성
export const getNaverLoginUrl = () => {
  const { clientId, redirectUri, state } = SOCIAL_CONFIG.naver;
  return `https://nid.naver.com/oauth2.0/authorize?response_type=code&client_id=${clientId}&redirect_uri=${encodeURIComponent(redirectUri)}&state=${state}`;
};

// 카카오 로그인 URL 생성
export const getKakaoLoginUrl = () => {
  const { clientId, redirectUri } = SOCIAL_CONFIG.kakao;
  return `https://kauth.kakao.com/oauth/authorize?response_type=code&client_id=${clientId}&redirect_uri=${encodeURIComponent(redirectUri)}`;
};
