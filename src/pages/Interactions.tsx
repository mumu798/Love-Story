import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Heart, Calendar, MessageCircle, Gift, Star, CheckCircle, X, Send, Coffee, Smile, Sparkles } from 'lucide-react';
import { toast } from 'sonner';
import Header from '../components/Header';
import Loading from '../components/Loading';
import Empty from '../components/Empty';

interface Interaction {
  id: number;
  type: 'checkin' | 'question' | 'letter';
  content: string;
  userId: number;
  userName: string;
  createdAt: string;
  metadata?: any;
}

interface CheckinStatus {
  hasCheckedInToday: boolean;
  consecutiveDays: number;
  totalPoints: number;
}

interface Question {
  id: number;
  question: string;
  category: string;
}

interface LetterForm {
  title: string;
  content: string;
}

interface AnswerForm {
  answer: string;
}

const Interactions: React.FC = () => {
  const [interactions, setInteractions] = useState<Interaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [checkinStatus, setCheckinStatus] = useState<CheckinStatus | null>(null);
  const [currentQuestion, setCurrentQuestion] = useState<Question | null>(null);
  const [showLetterModal, setShowLetterModal] = useState(false);
  const [showAnswerModal, setShowAnswerModal] = useState(false);
  const [letterForm, setLetterForm] = useState<LetterForm>({
    title: '',
    content: ''
  });
  const [answerForm, setAnswerForm] = useState<AnswerForm>({
    answer: ''
  });
  const [activeTab, setActiveTab] = useState<'checkin' | 'question' | 'letter'>('checkin');
  const [currentUser, setCurrentUser] = useState<any>(null);
  const [stats, setStats] = useState<any>(null);
  const navigate = useNavigate();

  useEffect(() => {
    loadCurrentUser();
    loadInteractions();
    loadCheckinStatus();
    loadStats();
  }, []);

  const loadCurrentUser = async () => {
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        navigate('/login');
        return;
      }

      const response = await fetch('/api/auth/me', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const data = await response.json();
      if (data.success) {
        setCurrentUser(data.data);
      }
    } catch (error) {
      console.error('Failed to load current user:', error);
    }
  };

  const loadInteractions = async () => {
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        navigate('/login');
        return;
      }

      const response = await fetch('/api/interactions/recent', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const data = await response.json();
      if (data.success) {
        setInteractions(data.data);
      } else {
        toast.error('加载互动记录失败');
      }
    } catch (error) {
      console.error('Failed to load interactions:', error);
      toast.error('网络错误');
    } finally {
      setLoading(false);
    }
  };

  const loadCheckinStatus = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/api/interactions/checkin/status', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const data = await response.json();
      if (data.success) {
        setCheckinStatus(data.data);
      }
    } catch (error) {
      console.error('Failed to load checkin status:', error);
    }
  };

  const loadStats = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/api/interactions/stats', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const data = await response.json();
      if (data.success) {
        setStats(data.data);
      }
    } catch (error) {
      console.error('Failed to load stats:', error);
    }
  };

  const handleCheckin = async () => {
    if (checkinStatus?.hasCheckedInToday) {
      toast.info('今天已经签到过了');
      return;
    }

    setSubmitting(true);
    
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/api/interactions/checkin', {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });

      const data = await response.json();
      if (data.success) {
        toast.success('签到成功！获得积分奖励');
        loadCheckinStatus();
        loadInteractions();
        loadStats();
      } else {
        toast.error(data.message || '签到失败');
      }
    } catch (error) {
      console.error('Failed to checkin:', error);
      toast.error('网络错误');
    } finally {
      setSubmitting(false);
    }
  };

  const loadRandomQuestion = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/api/interactions/question/random', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const data = await response.json();
      if (data.success) {
        setCurrentQuestion(data.data);
        setShowAnswerModal(true);
      } else {
        toast.error('获取问题失败');
      }
    } catch (error) {
      console.error('Failed to load question:', error);
      toast.error('网络错误');
    }
  };

  const handleAnswerQuestion = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!answerForm.answer.trim() || !currentQuestion) {
      toast.error('请输入回答');
      return;
    }

    setSubmitting(true);
    
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/api/interactions/question/answer', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
          questionId: currentQuestion.id,
          answer: answerForm.answer.trim()
        })
      });

      const data = await response.json();
      if (data.success) {
        toast.success('回答提交成功');
        setShowAnswerModal(false);
        setCurrentQuestion(null);
        setAnswerForm({ answer: '' });
        loadInteractions();
        loadStats();
      } else {
        toast.error(data.message || '提交失败');
      }
    } catch (error) {
      console.error('Failed to answer question:', error);
      toast.error('网络错误');
    } finally {
      setSubmitting(false);
    }
  };

  const handleSendLetter = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!letterForm.title.trim() || !letterForm.content.trim()) {
      toast.error('请填写标题和内容');
      return;
    }

    setSubmitting(true);
    
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/api/interactions/letter', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
          title: letterForm.title.trim(),
          content: letterForm.content.trim()
        })
      });

      const data = await response.json();
      if (data.success) {
        toast.success('情书发送成功');
        setShowLetterModal(false);
        resetLetterForm();
        loadInteractions();
        loadStats();
      } else {
        toast.error(data.message || '发送失败');
      }
    } catch (error) {
      console.error('Failed to send letter:', error);
      toast.error('网络错误');
    } finally {
      setSubmitting(false);
    }
  };

  const resetLetterForm = () => {
    setLetterForm({
      title: '',
      content: ''
    });
  };

  const handleLetterFormChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    setLetterForm(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleAnswerFormChange = (e: React.ChangeEvent<HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    setAnswerForm(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const getInteractionIcon = (type: string) => {
    switch (type) {
      case 'checkin':
        return <Calendar className="w-5 h-5 text-green-500" />;
      case 'question':
        return <MessageCircle className="w-5 h-5 text-blue-500" />;
      case 'letter':
        return <Heart className="w-5 h-5 text-red-500" />;
      default:
        return <Star className="w-5 h-5 text-gray-500" />;
    }
  };

  const getInteractionTitle = (type: string) => {
    switch (type) {
      case 'checkin':
        return '每日签到';
      case 'question':
        return '问答互动';
      case 'letter':
        return '电子情书';
      default:
        return '互动记录';
    }
  };

  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-pink-100 via-purple-50 to-pink-100">
        <Header />
        <div className="flex items-center justify-center min-h-[calc(100vh-4rem)]">
          <Loading type="hearts" message="加载互动功能中..." />
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-pink-100 via-purple-50 to-pink-100 relative">
      {/* 心形漂浮动画 */}
      <div className="floating-hearts"></div>
      
      <Header />

      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* 页面标题 */}
        <div className="text-center mb-8">
          <div className="heart-decoration mb-4"></div>
          <h1 className="gradient-text text-3xl font-bold mb-2">互动功能</h1>
          <p className="text-gray-600">增进感情的小互动 💕</p>
        </div>

        {/* 签到统计 */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
          <div className="romantic-card hover:scale-105 transition-all duration-300">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600 mb-1">连续签到</p>
                <p className="text-3xl font-bold gradient-text">{stats.consecutiveDays}天</p>
              </div>
              <div className="p-3 bg-gradient-to-br from-pink-100 to-rose-100 rounded-full">
                <Heart className="w-8 h-8 text-pink-500" />
              </div>
            </div>
          </div>
          
          <div className="romantic-card hover:scale-105 transition-all duration-300">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600 mb-1">总签到天数</p>
                <p className="text-3xl font-bold text-purple-600">{stats.totalDays}天</p>
              </div>
              <div className="p-3 bg-gradient-to-br from-purple-100 to-violet-100 rounded-full">
                <Calendar className="w-8 h-8 text-purple-500" />
              </div>
            </div>
          </div>
          
          <div className="romantic-card hover:scale-105 transition-all duration-300">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600 mb-1">爱心积分</p>
                <p className="text-3xl font-bold text-orange-600">{stats.lovePoints}</p>
              </div>
              <div className="p-3 bg-gradient-to-br from-orange-100 to-yellow-100 rounded-full">
                <Sparkles className="w-8 h-8 text-orange-500" />
              </div>
            </div>
          </div>
        </div>

        {/* 功能选项卡 */}
        <div className="flex space-x-1 mb-6 bg-white/50 backdrop-blur-sm rounded-xl p-1">
          <button
            onClick={() => setActiveTab('checkin')}
            className={`flex-1 flex items-center justify-center px-4 py-2 rounded-lg transition-all duration-200 ${
              activeTab === 'checkin'
                ? 'bg-white shadow-lg text-green-600'
                : 'text-gray-600 hover:text-green-600'
            }`}
          >
            <Calendar className="w-4 h-4 mr-2" />
            每日签到
          </button>
          <button
            onClick={() => setActiveTab('question')}
            className={`flex-1 flex items-center justify-center px-4 py-2 rounded-lg transition-all duration-200 ${
              activeTab === 'question'
                ? 'bg-white shadow-lg text-blue-600'
                : 'text-gray-600 hover:text-blue-600'
            }`}
          >
            <MessageCircle className="w-4 h-4 mr-2" />
            随机提问
          </button>
          <button
            onClick={() => setActiveTab('letter')}
            className={`flex-1 flex items-center justify-center px-4 py-2 rounded-lg transition-all duration-200 ${
              activeTab === 'letter'
                ? 'bg-white shadow-lg text-red-600'
                : 'text-gray-600 hover:text-red-600'
            }`}
          >
            <Heart className="w-4 h-4 mr-2" />
            电子情书
          </button>
        </div>

        {/* 功能内容 */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          {/* 左侧：功能操作 */}
          <div className="space-y-6">
            {activeTab === 'checkin' && (
              <div className="bg-white/80 backdrop-blur-sm rounded-xl p-6 shadow-lg">
                <div className="text-center">
                  <div className="w-20 h-20 bg-gradient-to-br from-green-400 to-green-600 rounded-full flex items-center justify-center mx-auto mb-4">
                    <Calendar className="w-10 h-10 text-white" />
                  </div>
                  <h3 className="text-xl font-semibold text-gray-800 mb-2">每日签到</h3>
                  
                  {checkinStatus && (
                    <div className="space-y-2 mb-6">
                      <p className="text-gray-600">
                        连续签到：<span className="font-semibold text-green-600">{checkinStatus.consecutiveDays}</span> 天
                      </p>
                      <p className="text-gray-600">
                        总积分：<span className="font-semibold text-yellow-600">{checkinStatus.totalPoints}</span>
                      </p>
                    </div>
                  )}
                  
                  <button
                    onClick={handleCheckin}
                    disabled={submitting || checkinStatus?.hasCheckedInToday}
                    className={`px-6 py-3 rounded-xl font-medium transition-all duration-200 ${
                      checkinStatus?.hasCheckedInToday
                        ? 'bg-gray-200 text-gray-500 cursor-not-allowed'
                        : 'bg-gradient-to-r from-green-500 to-green-600 text-white hover:from-green-600 hover:to-green-700 shadow-lg'
                    }`}
                  >
                    {submitting ? '签到中...' : checkinStatus?.hasCheckedInToday ? '今日已签到' : '立即签到'}
                  </button>
                </div>
              </div>
            )}

            {activeTab === 'question' && (
              <div className="bg-white/80 backdrop-blur-sm rounded-xl p-6 shadow-lg">
                <div className="text-center">
                  <div className="w-20 h-20 bg-gradient-to-br from-blue-400 to-blue-600 rounded-full flex items-center justify-center mx-auto mb-4">
                    <MessageCircle className="w-10 h-10 text-white" />
                  </div>
                  <h3 className="text-xl font-semibold text-gray-800 mb-2">随机提问</h3>
                  <p className="text-gray-600 mb-6">
                    获取一个随机问题，和TA一起回答，增进彼此了解
                  </p>
                  
                  <button
                    onClick={loadRandomQuestion}
                    className="px-6 py-3 bg-gradient-to-r from-blue-500 to-blue-600 text-white rounded-xl hover:from-blue-600 hover:to-blue-700 transition-all duration-200 shadow-lg"
                  >
                    <Coffee className="w-4 h-4 mr-2 inline" />
                    获取问题
                  </button>
                </div>
              </div>
            )}

            {activeTab === 'letter' && (
              <div className="bg-white/80 backdrop-blur-sm rounded-xl p-6 shadow-lg">
                <div className="text-center">
                  <div className="w-20 h-20 bg-gradient-to-br from-red-400 to-red-600 rounded-full flex items-center justify-center mx-auto mb-4">
                    <Heart className="w-10 h-10 text-white" />
                  </div>
                  <h3 className="text-xl font-semibold text-gray-800 mb-2">电子情书</h3>
                  <p className="text-gray-600 mb-6">
                    写一封情书给TA，表达你的爱意和想念
                  </p>
                  
                  <button
                    onClick={() => {
                      resetLetterForm();
                      setShowLetterModal(true);
                    }}
                    className="px-6 py-3 bg-gradient-to-r from-red-500 to-red-600 text-white rounded-xl hover:from-red-600 hover:to-red-700 transition-all duration-200 shadow-lg"
                  >
                    <Send className="w-4 h-4 mr-2 inline" />
                    写情书
                  </button>
                </div>
              </div>
            )}
          </div>

          {/* 右侧：互动记录 */}
          <div className="bg-white/80 backdrop-blur-sm rounded-xl p-6 shadow-lg">
            <h3 className="text-lg font-semibold text-gray-800 mb-4 flex items-center">
              <Smile className="w-5 h-5 mr-2 text-pink-500" />
              最近互动
            </h3>
            
            <div className="space-y-4 max-h-96 overflow-y-auto">
              {interactions.map((interaction) => (
                <div key={interaction.id} className="flex items-start space-x-3 p-3 bg-gray-50/50 rounded-lg">
                  <div className="flex-shrink-0 mt-1">
                    {getInteractionIcon(interaction.type)}
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center justify-between">
                      <p className="text-sm font-medium text-gray-800">
                        {getInteractionTitle(interaction.type)}
                      </p>
                      <p className="text-xs text-gray-500">
                        {formatDate(interaction.createdAt)}
                      </p>
                    </div>
                    <p className="text-sm text-gray-600 mt-1 line-clamp-2">
                      {interaction.content}
                    </p>
                    <p className="text-xs text-gray-500 mt-1">
                      by {interaction.userName}
                    </p>
                  </div>
                </div>
              ))}
              
              {interactions.length === 0 && (
                <div className="text-center py-8">
                  <Smile className="w-12 h-12 text-gray-300 mx-auto mb-2" />
                  <p className="text-gray-500">还没有互动记录</p>
                  <p className="text-gray-400 text-sm">开始你们的第一次互动吧</p>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* 回答问题模态框 */}
      {showAnswerModal && currentQuestion && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-2xl p-6 w-full max-w-md max-h-[90vh] overflow-y-auto">
            <h3 className="text-xl font-semibold text-gray-800 mb-4">回答问题</h3>
            
            <div className="mb-4 p-4 bg-blue-50 rounded-lg">
              <p className="text-blue-800 font-medium">{currentQuestion.question}</p>
              <p className="text-blue-600 text-sm mt-1">分类：{currentQuestion.category}</p>
            </div>
            
            <form onSubmit={handleAnswerQuestion} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  你的回答
                </label>
                <textarea
                  name="answer"
                  value={answerForm.answer}
                  onChange={handleAnswerFormChange}
                  rows={4}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  placeholder="分享你的想法..."
                  required
                />
              </div>
              
              <div className="flex space-x-3 pt-4">
                <button
                  type="button"
                  onClick={() => {
                    setShowAnswerModal(false);
                    setCurrentQuestion(null);
                    setAnswerForm({ answer: '' });
                  }}
                  className="flex-1 px-4 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 transition-colors duration-200"
                  disabled={submitting}
                >
                  取消
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  className="flex-1 px-4 py-2 bg-gradient-to-r from-blue-500 to-blue-600 text-white rounded-lg hover:from-blue-600 hover:to-blue-700 transition-all duration-200 disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {submitting ? '提交中...' : '提交回答'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* 写情书模态框 */}
      {showLetterModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-2xl p-6 w-full max-w-md max-h-[90vh] overflow-y-auto">
            <h3 className="text-xl font-semibold text-gray-800 mb-4">写情书</h3>
            
            <form onSubmit={handleSendLetter} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  标题
                </label>
                <input
                  type="text"
                  name="title"
                  value={letterForm.title}
                  onChange={handleLetterFormChange}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-red-500 focus:border-transparent"
                  placeholder="给这封情书起个标题"
                  required
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  内容
                </label>
                <textarea
                  name="content"
                  value={letterForm.content}
                  onChange={handleLetterFormChange}
                  rows={6}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-red-500 focus:border-transparent"
                  placeholder="写下你想对TA说的话..."
                  required
                />
              </div>
              
              <div className="flex space-x-3 pt-4">
                <button
                  type="button"
                  onClick={() => {
                    setShowLetterModal(false);
                    resetLetterForm();
                  }}
                  className="flex-1 px-4 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 transition-colors duration-200"
                  disabled={submitting}
                >
                  取消
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  className="flex-1 px-4 py-2 bg-gradient-to-r from-red-500 to-red-600 text-white rounded-lg hover:from-red-600 hover:to-red-700 transition-all duration-200 disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {submitting ? '发送中...' : '发送情书'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default Interactions;