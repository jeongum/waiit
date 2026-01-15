import React, { useState, useEffect } from 'react';
import { Shield, AlertTriangle, CheckCircle, X, ExternalLink, Newspaper } from 'lucide-react';
import logo from './assets/logo.png';

// 환경 변수에서 소셜 로그인 설정 읽기
const SOCIAL_CONFIG = {
  naver: {
    clientId: import.meta.env.VITE_NAVER_CLIENT_ID,
    redirectUri: import.meta.env.VITE_NAVER_REDIRECT_URI,
    state: import.meta.env.VITE_NAVER_STATE,
  },
  kakao: {
    clientId: import.meta.env.VITE_KAKAO_CLIENT_ID,
    redirectUri: import.meta.env.VITE_KAKAO_REDIRECT_URI,
  },
};

const BACKEND_URL = import.meta.env.VITE_BACKEND_URL;

export default function VoicePhishingDetector() {
  const [message, setMessage] = useState('');
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [showLoginModal, setShowLoginModal] = useState(false);
  const [analysisResult, setAnalysisResult] = useState(null);
  const [isAnalyzing, setIsAnalyzing] = useState(false);
  const [user, setUser] = useState(null);
  const [isLoading, setIsLoading] = useState(true); // 초기 로딩 상태
  const [availableCount, setAvailableCount] = useState(null);
  const [showQuotaModal, setShowQuotaModal] = useState(false);
  const [news, setNews] = useState([]);
  const [newsLoading, setNewsLoading] = useState(false);
  const [currentNewsIndex, setCurrentNewsIndex] = useState(0);

  // 페이지 로드 시 로그인 상태 확인 (서버에서 쿠키로 확인)
  useEffect(() => {
    checkLoginStatus();
    handleOAuthCallback();
  }, []);

  // 뉴스 자동 슬라이드 (3초마다)
  useEffect(() => {
    if (news.length > 1) {
      const interval = setInterval(() => {
        setCurrentNewsIndex((prev) => (prev + 1) % news.length);
      }, 3000);
      return () => clearInterval(interval);
    }
  }, [news]);

  // 서버에 로그인 상태 확인 요청
  const checkLoginStatus = async () => {
    try {
      const response = await fetch(`${BACKEND_URL}/api/member/info`, {
        method: 'GET',
        credentials: 'include', // 쿠키 포함
      });

      if (response.ok) {
        const result = await response.json();
        if (result.resultCode === 'SUCCESS' && result.data) {
          setIsLoggedIn(true);
          setUser(result.data); // data 안의 사용자 정보 저장
          // 로그인 성공 시 분석 가능 횟수 조회
          await fetchAvailableCount();
        } else {
          setIsLoggedIn(false);
          setUser(null);
          setAvailableCount(null);
        }
      } else {
        setIsLoggedIn(false);
        setUser(null);
        setAvailableCount(null);
      }
    } catch (error) {
      console.error('Login status check error:', error);
      setIsLoggedIn(false);
      setUser(null);
    } finally {
      setIsLoading(false);
    }
  };

  const handleOAuthCallback = async () => {
    const urlParams = new URLSearchParams(window.location.search);
    const code = urlParams.get('code');
    const state = urlParams.get('state');
    const path = window.location.pathname;

    if (!code || !path.includes('/oauth/callback/')) {
      return;
    }

    // 이미 처리된 코드인지 확인
    const processedCode = sessionStorage.getItem('oauth_processed_code');
    if (processedCode === code) {
      window.history.replaceState({}, document.title, '/');
      return;
    }

    sessionStorage.setItem('oauth_processed_code', code);
    
    const provider = path.includes('naver') ? 'naver' : 'kakao';
    
    try {
      const response = await fetch(`${BACKEND_URL}/api/auth/${provider}/callback`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        credentials: 'include',
        body: JSON.stringify({ code, state }),
      });

      if (response.ok) {
        // 로그인 성공 후 사용자 정보 다시 조회
        await checkLoginStatus();
      } else {
        alert('소셜 로그인에 실패했습니다.');
      }
    } catch (error) {
      console.error('OAuth callback error:', error);
      alert('로그인 처리 중 오류가 발생했습니다.');
    } finally {
      window.history.replaceState({}, document.title, '/');
      setTimeout(() => {
        sessionStorage.removeItem('oauth_processed_code');
      }, 5000);
    }
  };

  const handleNaverLogin = () => {
    const { clientId, redirectUri, state } = SOCIAL_CONFIG.naver;
    const naverAuthUrl = `https://nid.naver.com/oauth2.0/authorize?response_type=code&client_id=${clientId}&redirect_uri=${encodeURIComponent(redirectUri)}&state=${state}`;
    window.location.href = naverAuthUrl;
  };

  const handleKakaoLogin = () => {
    const { clientId, redirectUri } = SOCIAL_CONFIG.kakao;
    const kakaoAuthUrl = `https://kauth.kakao.com/oauth/authorize?response_type=code&client_id=${clientId}&redirect_uri=${encodeURIComponent(redirectUri)}`;
    window.location.href = kakaoAuthUrl;
  };

  // 분석 가능 횟수 조회
  const fetchAvailableCount = async () => {
    try {
      const response = await fetch(`${BACKEND_URL}/api/analysis/available-count`, {
        method: 'GET',
        credentials: 'include',
      });
      if (response.ok) {
        const data = await response.json();
        setAvailableCount(data.data ?? data);
      }
    } catch (error) {
      console.error('Available count fetch error:', error);
    }
  };

  // 뉴스 조회
  const fetchNews = async () => {
    setNewsLoading(true);
    setNews([]);
    try {
      const response = await fetch(`${BACKEND_URL}/api/news`, {
        method: 'GET',
        credentials: 'include',
      });
      if (response.ok) {
        const data = await response.json();
        if (data.resultCode === 'SUCCESS' && data.data) {
          setNews(data.data);
        }
      }
    } catch (error) {
      console.error('News fetch error:', error);
    } finally {
      setNewsLoading(false);
    }
  };

  const handleAnalyze = async () => {
    if (!isLoggedIn) {
      setShowLoginModal(true);
      return;
    }

    if (!message.trim()) {
      alert('문자 내용을 입력해주세요.');
      return;
    }

    // 쿼터 체크
    if (availableCount !== null && availableCount <= 0) {
      setShowQuotaModal(true);
      return;
    }

    setIsAnalyzing(true);
    setAnalysisResult(null);

    try {
      const response = await fetch(`${BACKEND_URL}/api/analysis/result`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        credentials: 'include',
        body: JSON.stringify({ message: message }),
      });

      if (response.ok) {
        const data = await response.json();
        const avgPercentage = Math.round(data.data.avgSimilarity);
        const maxPercentage = Math.round(data.data.maxSimilarity);
        
        setAnalysisResult({
          avgSimilarity: avgPercentage,
          maxSimilarity: maxPercentage,
          isSafe: avgPercentage < 30,
          message: avgPercentage < 30 
            ? '안전한 문자입니다.' 
            : avgPercentage < 70 
            ? '의심스러운 내용이 포함되어 있습니다.' 
            : '보이스피싱 가능성이 높습니다!'
        });
        // 분석 성공 후 횟수 업데이트 및 뉴스 가져오기
        await fetchAvailableCount();
        fetchNews();
      } else {
        alert('분석 중 오류가 발생했습니다. 다시 시도해주세요.');
      }
    } catch (error) {
      console.error('Analysis error:', error);
      alert('서버와 통신 중 오류가 발생했습니다.');
    } finally {
      setIsAnalyzing(false);
    }
  };

  const handleLogout = async () => {
    try {
      await fetch(`${BACKEND_URL}/api/auth/sign-out`, {
        method: 'DELETE',
        credentials: 'include', // 쿠키 포함
      });
    } catch (error) {
      console.error('Logout error:', error);
    } finally {
      setIsLoggedIn(false);
      setUser(null);
      setAvailableCount(null);
    }
  };

  const getRiskColor = (percentage) => {
    if (percentage < 30) return 'text-green-500';
    if (percentage < 70) return 'text-yellow-500';
    return 'text-red-500';
  };

  const getRiskBgColor = (percentage) => {
    if (percentage < 30) return 'bg-green-50 border-green-200';
    if (percentage < 70) return 'bg-yellow-50 border-yellow-200';
    return 'bg-red-50 border-red-200';
  };

  // 초기 로딩 중 표시
  if (isLoading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50 flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full size-12 border-b-4 border-blue-600 mx-auto mb-4"></div>
          <p className="text-gray-600">로딩 중...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50 flex flex-col">
      {/* Header */}
      <header className="bg-white shadow-sm">
        <div className="max-w-4xl mx-auto px-4 py-3 sm:py-4 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <img src={logo} alt="Wait 로고" className="h-6 sm:h-8 w-auto" />
          </div>
          <div className="flex items-center gap-2 sm:gap-4">
            {isLoggedIn ? (
              <div className="flex items-center gap-2 sm:gap-3">
                {user && (
                  <span className="hidden sm:inline text-sm text-gray-600">
                    <span className="font-semibold text-gray-800">{user.name}</span>님 안녕하세요!
                  </span>
                )}
                {availableCount !== null && (
                  <span className={`text-xs px-2 py-1 rounded-full ${
                    availableCount > 3 ? 'bg-blue-100 text-blue-700' : 
                    availableCount > 0 ? 'bg-yellow-100 text-yellow-700' : 'bg-red-100 text-red-700'
                  }`}>
                    {availableCount}/10
                  </span>
                )}
                <button
                  onClick={handleLogout}
                  className="text-gray-600 hover:text-gray-800 text-xs sm:text-sm"
                >
                  로그아웃
                </button>
              </div>
            ) : (
              <button
                onClick={() => setShowLoginModal(true)}
                className="text-blue-600 hover:text-blue-700 text-sm font-medium"
              >
                로그인
              </button>
            )}
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-grow max-w-4xl mx-auto px-4 py-6 sm:py-12 w-full">
        {/* Introduction */}
        <div className="text-center mb-8 sm:mb-12">
          <h2 className="text-2xl sm:text-4xl font-bold text-gray-900 mb-3 sm:mb-4">
            잠깐! 진짜 안전한 문자인가요?
          </h2>
          <p className="text-base sm:text-lg text-gray-600">
            의심되는 문자를 입력하면 웨잇이 스미싱 여부를 분석해드립니다
          </p>
        </div>

        {/* Input Section */}
        {!analysisResult && (
          <div className="bg-white rounded-2xl shadow-lg p-4 sm:p-8 mb-8">
            <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-3 gap-1">
              <label className="text-gray-700 font-semibold text-sm sm:text-base">
                문자 내용을 입력해 보세요!
              </label>
              <span className="text-xs text-gray-400">
                입력하신 데이터는 스미싱 탐지 학습에 활용될 수 있습니다.
              </span>
            </div>
            <textarea
              value={message}
              onChange={(e) => setMessage(e.target.value)}
              placeholder="예: 고객님 택배 배송불가 주소 배송불가 즉시주소 변경 부탁드립니다."
              className="w-full h-40 sm:h-48 p-3 sm:p-4 border-2 border-gray-200 rounded-xl focus:border-blue-500 focus:outline-none resize-none text-gray-700 text-sm sm:text-base"
              maxLength={500}
            />
            <div className="flex items-center justify-between mt-2">
              <div className="flex items-center gap-2">
                <span className="text-xs sm:text-sm text-gray-400">
                  {message.length}/500
                </span>
                {isLoggedIn && availableCount !== null && (
                  <span className={`text-xs ${
                    availableCount > 0 ? 'text-blue-500' : 'text-red-500'
                  }`}>
                    • 남은 {availableCount}회
                  </span>
                )}
              </div>
              <button
                onClick={handleAnalyze}
                disabled={!message.trim() || isAnalyzing || (isLoggedIn && availableCount === 0)}
                className="px-4 sm:px-6 py-2 bg-blue-600 text-white rounded-lg font-semibold hover:bg-blue-700 disabled:bg-gray-300 disabled:cursor-not-allowed transition-colors text-sm"
              >
                분석하기
              </button>
            </div>
          </div>
        )}

        {/* Analysis Loading */}
        {isAnalyzing && (
          <div className="bg-white rounded-2xl shadow-lg p-8 sm:p-12 text-center">
            <div className="animate-spin rounded-full size-12 sm:size-16 border-b-4 border-blue-600 mx-auto mb-4 sm:mb-6"></div>
            <h3 className="text-xl font-semibold text-gray-700">분석 중...</h3>
            <p className="text-gray-500 mt-2">문자를 분석하고 있습니다</p>
          </div>
        )}

        {/* Analysis Result */}
        {analysisResult && !isAnalyzing && (
          <div className="space-y-4 sm:space-y-6">
            <div className={`rounded-2xl shadow-lg p-4 sm:p-8 border-2 ${getRiskBgColor(analysisResult.avgSimilarity)}`}>
              <div className="text-center mb-6 sm:mb-8">
                <div className="flex items-center justify-center mb-3 sm:mb-4">
                  {analysisResult.isSafe ? (
                    <CheckCircle className="size-10 sm:size-12 text-green-500" />
                  ) : (
                    <AlertTriangle className="size-10 sm:size-12 text-yellow-500" />
                  )}
                </div>
                <h3 className="text-xl sm:text-2xl font-bold text-gray-800 mb-2">
                  {analysisResult.isSafe ? '안전' : '주의'}
                </h3>
                <p className="text-sm sm:text-base text-gray-600">{analysisResult.message}</p>
              </div>

              {/* Concentric Circular Progress */}
              <div className="flex flex-col items-center mb-6 sm:mb-8">
                <div className="relative size-44 sm:size-56">
                  {/* Outer Circle - Max Similarity */}
                  <svg className="absolute inset-0 transform -rotate-90 size-44 sm:size-56">
                    <circle
                      cx="50%"
                      cy="50%"
                      r="45%"
                      stroke="currentColor"
                      strokeWidth="10"
                      fill="none"
                      className="text-gray-200"
                    />
                    <circle
                      cx="50%"
                      cy="50%"
                      r="45%"
                      stroke="currentColor"
                      strokeWidth="10"
                      fill="none"
                      strokeDasharray={628}
                      strokeDashoffset={628 - (628 * analysisResult.maxSimilarity) / 100}
                      className={getRiskColor(analysisResult.maxSimilarity)}
                      strokeLinecap="round"
                      style={{ opacity: 0.5 }}
                    />
                  </svg>
                  {/* Inner Circle - Avg Similarity */}
                  <svg className="absolute inset-0 transform -rotate-90 size-44 sm:size-56">
                    <circle
                      cx="50%"
                      cy="50%"
                      r="32%"
                      stroke="currentColor"
                      strokeWidth="12"
                      fill="none"
                      className="text-gray-100"
                    />
                    <circle
                      cx="50%"
                      cy="50%"
                      r="32%"
                      stroke="currentColor"
                      strokeWidth="12"
                      fill="none"
                      strokeDasharray={440}
                      strokeDashoffset={440 - (440 * analysisResult.avgSimilarity) / 100}
                      className={getRiskColor(analysisResult.avgSimilarity)}
                      strokeLinecap="round"
                    />
                  </svg>
                  <div className="absolute inset-0 flex flex-col items-center justify-center">
                    <span className={`text-3xl sm:text-4xl font-bold ${getRiskColor(analysisResult.avgSimilarity)}`}>
                      {analysisResult.avgSimilarity}%
                    </span>
                    <span className="text-xs text-gray-500 mt-1">스미싱 유사도</span>
                  </div>
                </div>
                {/* Legend */}
                <div className="flex flex-col sm:flex-row items-center gap-2 sm:gap-6 mt-4">
                  <div className="flex items-center gap-2">
                    <div className={`size-3 rounded-full ${
                      analysisResult.avgSimilarity < 30 ? 'bg-green-500' :
                      analysisResult.avgSimilarity < 70 ? 'bg-yellow-500' : 'bg-red-500'
                    }`}></div>
                    <span className="text-xs text-gray-600">평균 유사도 {analysisResult.avgSimilarity}%</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <div className={`size-3 rounded-full opacity-50 ${
                      analysisResult.maxSimilarity < 30 ? 'bg-green-500' :
                      analysisResult.maxSimilarity < 70 ? 'bg-yellow-500' : 'bg-red-500'
                    }`}></div>
                    <span className="text-xs text-gray-600">최대 유사도 {analysisResult.maxSimilarity}%</span>
                  </div>
                </div>
              </div>

              {/* Tips */}
              <div className="bg-white/50 rounded-xl p-4 sm:p-6">
                <h4 className="font-semibold text-gray-800 mb-3 text-sm sm:text-base">꼭 확인해주세요!</h4>
                <ul className="space-y-2 text-xs sm:text-sm text-gray-700">
                  <li>• 출처가 불분명한 링크는 클릭하지 마세요</li>
                  <li>• 개인정보나 금융정보를 요구하면 의심하세요</li>
                  <li>• 급하게 행동을 요구하는 문자는 주의하세요</li>
                </ul>
              </div>
            </div>

            {/* 최신 스미싱 뉴스 */}
            <div className="bg-white rounded-2xl shadow-lg p-4 sm:p-6 mt-4 sm:mt-6">
              <div className="flex items-center justify-between mb-4">
                <div className="flex items-center gap-2">
                  <h4 className="font-semibold text-gray-800 text-sm sm:text-base">최신 스미싱 뉴스</h4>
                </div>
                {news.length > 1 && (
                  <div className="flex items-center gap-1.5">
                    {news.map((_, idx) => (
                      <button
                        key={idx}
                        onClick={() => setCurrentNewsIndex(idx)}
                        className={`h-2 rounded-full transition-all duration-300 ${
                          idx === currentNewsIndex ? 'bg-blue-600 w-6' : 'bg-gray-300 hover:bg-gray-400 w-2'
                        }`}
                      />
                    ))}
                  </div>
                )}
              </div>
              
              {newsLoading ? (
                <div className="flex items-center justify-center py-8">
                  <div className="animate-spin rounded-full size-8 border-b-2 border-blue-600"></div>
                </div>
              ) : news.length > 0 ? (
                <div className="relative overflow-hidden" style={{ minHeight: '120px' }}>
                  {news.map((item, index) => (
                    <a
                      key={index}
                      href={item.link}
                      target="_blank"
                      rel="noopener noreferrer"
                      className={`block p-4 bg-gray-50 hover:bg-blue-50 rounded-xl transition-all duration-500 ease-in-out group ${
                        index === currentNewsIndex 
                          ? 'opacity-100 transform translate-x-0' 
                          : 'opacity-0 transform translate-x-full absolute inset-0 pointer-events-none'
                      }`}
                    >
                      <div className="flex items-start justify-between gap-3">
                        <div className="flex-1 min-w-0">
                          <h5 className="font-medium text-gray-800 group-hover:text-blue-600 transition-colors line-clamp-2 text-sm">
                            {item.title.replace(/<[^>]*>/g, '')}
                          </h5>
                          <p className="text-xs text-gray-500 mt-1 line-clamp-2">
                            {item.description.replace(/<[^>]*>/g, '')}
                          </p>
                          <span className="text-xs text-gray-400 mt-2 block">
                            {item.pubDate}
                          </span>
                        </div>
                        <ExternalLink className="size-4 text-gray-400 group-hover:text-blue-500 flex-shrink-0 mt-1" />
                      </div>
                    </a>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-gray-500 text-center py-4">뉴스를 불러오는 중...</p>
              )}
            </div>

            <button
              onClick={() => {
                setAnalysisResult(null);
                setMessage('');
                setNews([]);
                setCurrentNewsIndex(0);
              }}
              className="w-full py-3 bg-gray-600 text-white rounded-xl font-semibold hover:bg-gray-700 transition-colors"
            >
              다시 분석하기
            </button>
          </div>
        )}
      </main>

      {/* Footer */}
      <footer className="bg-white border-t border-gray-200 mt-auto">
        <div className="max-w-4xl mx-auto px-4 py-8 sm:py-12">
          {/* Service Info */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6 sm:gap-8 mb-6 sm:mb-8">
            <div>
              <h3 className="text-base sm:text-lg font-bold text-gray-800 mb-2 sm:mb-3">웨잇(Wait)이란?</h3>
              <p className="text-xs sm:text-sm text-gray-600 leading-relaxed">
                웨잇은 축적된 스미싱 데이터를 기반으로 문자의 스미싱 유사도를 분석해드리는 서비스입니다.
                벡터 데이터베이스를 활용하여 입력하신 문자와 기존 스미싱 데이터 간의 유사도를 측정합니다.
              </p>
            </div>
            <div>
              <h3 className="text-base sm:text-lg font-bold text-gray-800 mb-2 sm:mb-3">서비스 안내</h3>
              <ul className="text-xs sm:text-sm text-gray-600 space-y-2">
                <li className="flex items-center gap-2">
                  <span className="text-blue-600">✓</span>
                  한 달에 10회 무료 분석 제공
                </li>
                <li className="flex items-center gap-2">
                  <span className="text-blue-600">✓</span>
                  실시간 스미싱 유사도 분석
                </li>
                <li className="flex items-center gap-2">
                  <span className="text-blue-600">✓</span>
                  지속적인 데이터 업데이트
                </li>
              </ul>
            </div>
          </div>

          {/* Divider */}
          <div className="border-t border-gray-200 pt-6 sm:pt-8">
            <div className="flex flex-col md:flex-row items-center justify-between gap-3 sm:gap-4">
              <div className="flex items-center gap-2">
                <img src={logo} alt="Wait 로고" className="h-5 sm:h-6 w-auto" />
              </div>
              <div className="flex items-center gap-4 text-xs sm:text-sm text-gray-500">
                <a href="mailto:waiittoopen@gmail.com" className="hover:text-blue-600 transition-colors">
                  contact: waiittoopen@gmail.com
                </a>
              </div>
            </div>
            <p className="text-center text-[10px] sm:text-xs text-gray-400 mt-4 sm:mt-6">
              © 2026 Wait. 본 서비스는 참고용이며, 분석 결과에 대한 최종 판단은 사용자에게 있습니다.<br />
              입력된 문자 데이터는 서비스 개선 및 스미싱 탐지 학습에 활용될 수 있습니다.
            </p>
          </div>
        </div>
      </footer>

      {/* Login Modal */}
      {showLoginModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-2xl shadow-2xl max-w-md w-full p-6 sm:p-8 relative overflow-hidden">
            <div className="absolute -top-10 -right-10 size-32 sm:size-40 bg-blue-100 rounded-full opacity-50"></div>
            <div className="absolute -bottom-10 -left-10 size-24 sm:size-32 bg-green-100 rounded-full opacity-50"></div>
            
            <button
              onClick={() => setShowLoginModal(false)}
              className="absolute top-4 right-4 text-gray-400 hover:text-gray-600 z-10"
            >
              <X className="size-6" />
            </button>
            
            <div className="relative z-10">
              <div className="text-center mb-6 sm:mb-8">
                <div className="size-16 sm:size-20 bg-gradient-to-br from-blue-500 to-blue-600 rounded-full flex items-center justify-center mx-auto mb-3 sm:mb-4 shadow-lg">
                  <Shield className="size-8 sm:size-10 text-white" />
                </div>
                <h2 className="text-xl sm:text-2xl font-bold text-gray-800 mb-2">3초 만에 로그인하고</h2>
                <p className="text-base sm:text-lg font-semibold text-blue-600">스미싱 위험에서 벗어나세요! 🛡️</p>
                <p className="text-xs sm:text-sm text-gray-500 mt-2 sm:mt-3">
                  빠른 소셜 로그인으로 바로 시작하세요
                </p>
              </div>

              <div className="space-y-3">
                <button
                  onClick={handleNaverLogin}
                  className="w-full py-3 sm:py-4 bg-[#03C75A] text-white rounded-xl font-semibold hover:bg-[#02b351] transition-all hover:scale-[1.02] active:scale-[0.98] flex items-center justify-center gap-2 sm:gap-3 shadow-md text-sm sm:text-base"
                >
                  <svg className="size-5 sm:size-6" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M16.273 12.845L7.376 0H0v24h7.727V11.155L16.624 24H24V0h-7.727z"/>
                  </svg>
                  네이버로 3초 만에 시작하기
                </button>
                
                <button
                  onClick={handleKakaoLogin}
                  className="w-full py-3 sm:py-4 bg-[#FEE500] text-[#000000D9] rounded-xl font-semibold hover:bg-[#F5DC00] transition-all hover:scale-[1.02] active:scale-[0.98] flex items-center justify-center gap-2 sm:gap-3 shadow-md text-sm sm:text-base"
                >
                  <svg className="size-5 sm:size-6" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M12 3C6.477 3 2 6.463 2 10.714c0 2.745 1.845 5.147 4.6 6.48-.142.51-.92 3.293-.95 3.514 0 0-.02.166.088.23.108.063.235.014.235.014.31-.043 3.59-2.35 4.155-2.749.614.086 1.248.131 1.872.131 5.523 0 10-3.463 10-7.62C22 6.463 17.523 3 12 3z"/>
                  </svg>
                  카카오로 3초 만에 시작하기
                </button>
              </div>

              <div className="mt-6 sm:mt-8 pt-4 sm:pt-6 border-t border-gray-100">
                <div className="flex items-center justify-center gap-2 text-xs sm:text-sm text-gray-500">
                  <CheckCircle className="size-4 text-green-500" />
                  <span>개인정보는 안전하게 보호됩니다</span>
                </div>
                <p className="text-center text-[10px] sm:text-xs text-gray-400 mt-2 sm:mt-3">
                  로그인 시 서비스 이용약관에 동의하게 됩니다
                </p>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Quota Exceeded Modal */}
      {showQuotaModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-2xl shadow-2xl max-w-md w-full p-6 sm:p-8 relative overflow-hidden">
            <div className="absolute -top-10 -right-10 size-32 sm:size-40 bg-red-100 rounded-full opacity-50"></div>
            <div className="absolute -bottom-10 -left-10 size-24 sm:size-32 bg-orange-100 rounded-full opacity-50"></div>
            
            <button
              onClick={() => setShowQuotaModal(false)}
              className="absolute top-4 right-4 text-gray-400 hover:text-gray-600 z-10"
            >
              <X className="size-6" />
            </button>
            
            <div className="relative z-10">
              <div className="text-center mb-4 sm:mb-6">
                <div className="size-16 sm:size-20 bg-gradient-to-br from-red-500 to-orange-500 rounded-full flex items-center justify-center mx-auto mb-3 sm:mb-4 shadow-lg">
                  <AlertTriangle className="size-8 sm:size-10 text-white" />
                </div>
                <h2 className="text-xl sm:text-2xl font-bold text-gray-800 mb-2">이번 달 분석 횟수 소진</h2>
                <p className="text-base sm:text-lg font-semibold text-red-600">월간 무료 분석 한도에 도달했습니다</p>
              </div>

              <div className="bg-gray-50 rounded-xl p-3 sm:p-4 mb-4 sm:mb-6">
                <div className="flex items-center justify-between mb-2">
                  <span className="text-xs sm:text-sm text-gray-600">이번 달 사용량</span>
                  <span className="text-xs sm:text-sm font-bold text-red-600">10/10회 사용</span>
                </div>
                <div className="w-full bg-gray-200 rounded-full h-2">
                  <div className="bg-red-500 h-2 rounded-full w-full"></div>
                </div>
                <p className="text-[10px] sm:text-xs text-gray-500 mt-2 text-center">
                  매월 1일에 분석 횟수가 초기화됩니다
                </p>
              </div>

              <div className="space-y-3">
                <div className="bg-blue-50 rounded-xl p-3 sm:p-4">
                  <h4 className="font-semibold text-blue-800 mb-2 text-sm sm:text-base">💡 다음 달까지 기다려주세요</h4>
                  <p className="text-xs sm:text-sm text-blue-700">
                    무료 서비스로 한 달에 10회까지 분석이 가능합니다.
                    다음 달 1일에 분석 횟수가 자동으로 충전됩니다.
                  </p>
                </div>
              </div>

              <button
                onClick={() => setShowQuotaModal(false)}
                className="w-full mt-4 sm:mt-6 py-3 bg-gray-600 text-white rounded-xl font-semibold hover:bg-gray-700 transition-colors text-sm sm:text-base"
              >
                확인
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}