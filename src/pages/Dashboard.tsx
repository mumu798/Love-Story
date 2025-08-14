import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Heart, Calendar, CheckSquare, BookOpen, Camera, Sparkles, Settings, LogOut, Users, Clock } from 'lucide-react';
import { toast } from 'sonner';
import Header from '../components/Header';
import Loading from '../components/Loading';
import Empty from '../components/Empty';

interface User {
  id: number;
  username: string;
  displayName: string;
  role: string;
}

interface DashboardStats {
  daysTogetherCount: number;
  pendingTodosCount: number;
  totalPhotosCount: number;
  upcomingAnniversariesCount: number;
}

interface Anniversary {
  id: number;
  title: string;
  date: string;
  daysUntil: number;
}

interface Todo {
  id: number;
  title: string;
  dueDate: string;
  priority: string;
}

const Dashboard: React.FC = () => {
  const [user, setUser] = useState<User | null>(null);
  const [partner, setPartner] = useState<User | null>(null);
  const [stats, setStats] = useState<DashboardStats>({
    daysTogetherCount: 0,
    pendingTodosCount: 0,
    totalPhotosCount: 0,
    upcomingAnniversariesCount: 0
  });
  const [upcomingAnniversaries, setUpcomingAnniversaries] = useState<Anniversary[]>([]);
  const [pendingTodos, setPendingTodos] = useState<Todo[]>([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    loadDashboardData();
  }, []);

  const loadDashboardData = async () => {
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        navigate('/login');
        return;
      }

      // 获取当前用户信息
      const userResponse = await fetch('/api/users/me', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const userData = await userResponse.json();
      if (userData.success) {
        setUser(userData.data);
      }

      // 获取对方用户信息
      const partnerResponse = await fetch('/api/users/partner', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const partnerData = await partnerResponse.json();
      if (partnerData.success) {
        setPartner(partnerData.data);
      }

      // 获取仪表盘统计数据
      const statsResponse = await fetch('/api/system/dashboard-stats', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const statsData = await statsResponse.json();
      if (statsData.success) {
        setStats(statsData.data);
      }

      // 获取即将到来的纪念日
      const anniversariesResponse = await fetch('/api/anniversaries/upcoming?limit=3', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const anniversariesData = await anniversariesResponse.json();
      if (anniversariesData.success) {
        setUpcomingAnniversaries(anniversariesData.data);
      }

      // 获取待办事项
      const todosResponse = await fetch('/api/todos/pending?limit=3', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const todosData = await todosResponse.json();
      if (todosData.success) {
        setPendingTodos(todosData.data);
      }

    } catch (error) {
      console.error('Failed to load dashboard data:', error);
      toast.error('加载数据失败');
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    navigate('/login');
    toast.success('已退出登录');
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-pink-100 via-purple-50 to-pink-100 flex items-center justify-center">
        <div className="text-center">
          <div className="w-12 h-12 border-4 border-pink-500 border-t-transparent rounded-full animate-spin mx-auto mb-4"></div>
          <p className="text-gray-600">加载中...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-pink-50 via-purple-50 to-pink-50">
      <Header user={user} onLogout={handleLogout} />

      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {loading ? (
          <Loading message="加载仪表盘数据..." type="hearts" size="lg" />
        ) : (
          <div className="space-y-8 fade-in-up">
            {/* Welcome Section */}
            <div className="romantic-card p-8 text-center">
              <div className="mb-6">
                <div className="flex justify-center mb-4">
                  <div className="relative">
                    <Heart className="w-16 h-16 text-pink-500 pulse-gentle" fill="currentColor" />
                    <div className="absolute -top-2 -right-2 w-6 h-6 bg-purple-500 rounded-full flex items-center justify-center">
                      <Sparkles className="w-3 h-3 text-white" />
                    </div>
                  </div>
                </div>
                <h2 className="text-3xl font-bold gradient-text mb-2">
                  欢迎回来，{user?.displayName}！
                </h2>
                <p className="text-gray-600 text-lg">
                  {partner ? `和${partner.displayName}一起度过美好时光 💕` : '等待你的另一半加入 💝'}
                </p>
              </div>
              
              <div className="flex justify-center items-center space-x-8">
                <div className="text-center">
                  <div className="text-4xl font-bold gradient-text mb-2">
                    {stats.daysTogetherCount || 0}
                  </div>
                  <div className="text-sm text-gray-500 flex items-center justify-center">
                    <Clock className="w-4 h-4 mr-1" />
                    在一起的天数
                  </div>
                </div>
                {partner && (
                  <div className="text-center">
                    <div className="flex items-center justify-center mb-2">
                      <Users className="w-8 h-8 text-purple-500" />
                    </div>
                    <div className="text-sm text-gray-500">
                      {partner.displayName}
                    </div>
                  </div>
                )}
              </div>
            </div>

            {/* Stats Grid */}
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
              <div className="romantic-card p-6 hover:scale-105 transition-transform duration-300">
                <div className="flex items-center">
                  <div className="p-3 bg-gradient-to-r from-blue-400 to-blue-600 rounded-full">
                    <Calendar className="w-6 h-6 text-white" />
                  </div>
                  <div className="ml-4">
                    <div className="text-2xl font-bold gradient-text">
                      {stats.upcomingAnniversariesCount || 0}
                    </div>
                    <div className="text-sm text-gray-500">纪念日</div>
                  </div>
                </div>
              </div>
              
              <div className="romantic-card p-6 hover:scale-105 transition-transform duration-300">
                <div className="flex items-center">
                  <div className="p-3 bg-gradient-to-r from-green-400 to-green-600 rounded-full">
                    <BookOpen className="w-6 h-6 text-white" />
                  </div>
                  <div className="ml-4">
                    <div className="text-2xl font-bold gradient-text">
                      0
                    </div>
                    <div className="text-sm text-gray-500">日记</div>
                  </div>
                </div>
              </div>
              
              <div className="romantic-card p-6 hover:scale-105 transition-transform duration-300">
                <div className="flex items-center">
                  <div className="p-3 bg-gradient-to-r from-purple-400 to-purple-600 rounded-full">
                    <Camera className="w-6 h-6 text-white" />
                  </div>
                  <div className="ml-4">
                    <div className="text-2xl font-bold gradient-text">
                      {stats.totalPhotosCount || 0}
                    </div>
                    <div className="text-sm text-gray-500">照片</div>
                  </div>
                </div>
              </div>
              
              <div className="romantic-card p-6 hover:scale-105 transition-transform duration-300">
                <div className="flex items-center">
                  <div className="p-3 bg-gradient-to-r from-orange-400 to-orange-600 rounded-full">
                    <CheckSquare className="w-6 h-6 text-white" />
                  </div>
                  <div className="ml-4">
                    <div className="text-2xl font-bold gradient-text">
                      {stats.pendingTodosCount || 0}
                    </div>
                    <div className="text-sm text-gray-500">待办事项</div>
                  </div>
                </div>
              </div>
            </div>

            {/* 主要内容区域 */}
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
              {/* 即将到来的纪念日 */}
              <div className="romantic-card p-6">
                <div className="flex items-center justify-between mb-4">
                  <h3 className="text-lg font-semibold gradient-text flex items-center">
                    <Calendar className="w-5 h-5 text-pink-500 mr-2" />
                    即将到来的纪念日
                  </h3>
                  <button
                    onClick={() => navigate('/anniversaries')}
                    className="romantic-button-sm"
                  >
                    查看全部
                  </button>
                </div>
                <div className="space-y-3">
                  {upcomingAnniversaries.length > 0 ? (
                    upcomingAnniversaries.slice(0, 3).map((anniversary) => (
                      <div key={anniversary.id} className="flex items-center justify-between p-4 bg-gradient-to-r from-pink-50 to-purple-50 rounded-xl border border-pink-100 hover:shadow-md transition-all duration-200">
                        <div>
                          <p className="font-medium text-gray-800">{anniversary.title}</p>
                          <p className="text-sm text-gray-600">{anniversary.date}</p>
                        </div>
                        <div className="text-right">
                          <p className="text-sm font-medium text-pink-600">
                            {anniversary.daysUntil === 0 ? '今天' : `${anniversary.daysUntil}天后`}
                          </p>
                        </div>
                      </div>
                    ))
                  ) : (
                    <Empty 
                      message="暂无即将到来的纪念日" 
                      icon="heart"
                      action={{
                        text: "添加纪念日",
                        onClick: () => navigate('/anniversaries')
                      }}
                    />
                  )}
                </div>
              </div>

              {/* 待办事项 */}
              <div className="romantic-card p-6">
                <div className="flex items-center justify-between mb-4">
                  <h3 className="text-lg font-semibold gradient-text flex items-center">
                    <CheckSquare className="w-5 h-5 text-purple-500 mr-2" />
                    待办事项
                  </h3>
                  <button
                    onClick={() => navigate('/todos')}
                    className="romantic-button-sm"
                  >
                    查看全部
                  </button>
                </div>
                <div className="space-y-3">
                  {pendingTodos.length > 0 ? (
                    pendingTodos.slice(0, 3).map((todo) => (
                      <div key={todo.id} className="flex items-center justify-between p-4 bg-gradient-to-r from-purple-50 to-pink-50 rounded-xl border border-purple-100 hover:shadow-md transition-all duration-200">
                        <div className="flex items-center">
                          <input
                            type="checkbox"
                            checked={false}
                            className="mr-3 h-4 w-4 text-purple-600 rounded focus:ring-purple-500"
                            readOnly
                          />
                          <div>
                            <p className="font-medium text-gray-800">{todo.title}</p>
                            <p className="text-sm text-gray-600">
                              {todo.dueDate ? `截止：${todo.dueDate}` : '无截止日期'}
                            </p>
                          </div>
                        </div>
                        <div className="text-right">
                          <span className={`px-3 py-1 rounded-full text-xs font-medium ${
                            todo.priority === 'HIGH' ? 'bg-red-100 text-red-600' :
                            todo.priority === 'MEDIUM' ? 'bg-yellow-100 text-yellow-600' :
                            'bg-green-100 text-green-600'
                          }`}>
                            {todo.priority === 'HIGH' ? '高' : todo.priority === 'MEDIUM' ? '中' : '低'}
                          </span>
                        </div>
                      </div>
                    ))
                  ) : (
                    <Empty 
                      message="暂无待办事项" 
                      icon="sparkles"
                      action={{
                        text: "添加待办",
                        onClick: () => navigate('/todos')
                      }}
                    />
                  )}
                </div>
              </div>
            </div>

            {/* 快捷功能 */}
            <div className="romantic-card p-6">
              <h3 className="text-lg font-semibold gradient-text mb-6 text-center">快捷功能</h3>
              <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                <button
                  onClick={() => navigate('/diary')}
                  className="group flex flex-col items-center p-6 bg-gradient-to-br from-pink-50 to-pink-100 rounded-xl hover:from-pink-100 hover:to-pink-200 transition-all duration-300 transform hover:scale-105 hover:shadow-lg border border-pink-200"
                >
                  <div className="p-3 bg-pink-500 rounded-full mb-3 group-hover:bg-pink-600 transition-colors duration-300">
                    <BookOpen className="w-6 h-6 text-white" />
                  </div>
                  <span className="text-sm font-medium text-gray-700 group-hover:text-pink-700">情感日记</span>
                </button>
                
                <button
                  onClick={() => navigate('/photos')}
                  className="group flex flex-col items-center p-6 bg-gradient-to-br from-purple-50 to-purple-100 rounded-xl hover:from-purple-100 hover:to-purple-200 transition-all duration-300 transform hover:scale-105 hover:shadow-lg border border-purple-200"
                >
                  <div className="p-3 bg-purple-500 rounded-full mb-3 group-hover:bg-purple-600 transition-colors duration-300">
                    <Camera className="w-6 h-6 text-white" />
                  </div>
                  <span className="text-sm font-medium text-gray-700 group-hover:text-purple-700">私密相册</span>
                </button>
                
                <button
                  onClick={() => navigate('/interactions')}
                  className="group flex flex-col items-center p-6 bg-gradient-to-br from-green-50 to-green-100 rounded-xl hover:from-green-100 hover:to-green-200 transition-all duration-300 transform hover:scale-105 hover:shadow-lg border border-green-200"
                >
                  <div className="p-3 bg-green-500 rounded-full mb-3 group-hover:bg-green-600 transition-colors duration-300">
                    <Users className="w-6 h-6 text-white" />
                  </div>
                  <span className="text-sm font-medium text-gray-700 group-hover:text-green-700">互动功能</span>
                </button>
                
                <button
                  onClick={() => navigate('/settings')}
                  className="group flex flex-col items-center p-6 bg-gradient-to-br from-yellow-50 to-yellow-100 rounded-xl hover:from-yellow-100 hover:to-yellow-200 transition-all duration-300 transform hover:scale-105 hover:shadow-lg border border-yellow-200"
                >
                  <div className="p-3 bg-yellow-500 rounded-full mb-3 group-hover:bg-yellow-600 transition-colors duration-300">
                    <Settings className="w-6 h-6 text-white" />
                  </div>
                  <span className="text-sm font-medium text-gray-700 group-hover:text-yellow-700">系统设置</span>
                </button>
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
};

export default Dashboard;