import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Calendar, Plus, Heart, Gift, Edit, Trash2 } from 'lucide-react';
import { toast } from 'sonner';
import Header from '../components/Header';
import Loading from '../components/Loading';
import Empty from '../components/Empty';

interface Anniversary {
  id: number;
  title: string;
  date: string;
  description?: string;
  isCore: boolean;
  reminderEnabled: boolean;
  reminderDays: number;
  createdAt: string;
  daysUntil?: number;
}

interface CreateAnniversaryForm {
  title: string;
  date: string;
  description: string;
  isCore: boolean;
  reminderEnabled: boolean;
  reminderDays: number;
}

const Anniversaries: React.FC = () => {
  const [anniversaries, setAnniversaries] = useState<Anniversary[]>([]);
  const [loading, setLoading] = useState(true);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [editingAnniversary, setEditingAnniversary] = useState<Anniversary | null>(null);
  const [form, setForm] = useState<CreateAnniversaryForm>({
    title: '',
    date: '',
    description: '',
    isCore: false,
    reminderEnabled: true,
    reminderDays: 7
  });
  const [activeTab, setActiveTab] = useState<'all' | 'core' | 'custom'>('all');
  const navigate = useNavigate();

  useEffect(() => {
    loadAnniversaries();
  }, []);

  const loadAnniversaries = async () => {
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        navigate('/login');
        return;
      }

      const response = await fetch('/api/anniversaries', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const data = await response.json();
      if (data.success) {
        setAnniversaries(data.data);
      } else {
        toast.error('加载纪念日失败');
      }
    } catch (error) {
      console.error('Failed to load anniversaries:', error);
      toast.error('网络错误');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!form.title || !form.date) {
      toast.error('请填写标题和日期');
      return;
    }

    try {
      const token = localStorage.getItem('token');
      const url = editingAnniversary ? `/api/anniversaries/${editingAnniversary.id}` : '/api/anniversaries';
      const method = editingAnniversary ? 'PUT' : 'POST';
      
      const response = await fetch(url, {
        method,
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify(form)
      });

      const data = await response.json();
      if (data.success) {
        toast.success(editingAnniversary ? '纪念日更新成功' : '纪念日创建成功');
        setShowCreateModal(false);
        setEditingAnniversary(null);
        resetForm();
        loadAnniversaries();
      } else {
        toast.error(data.message || '操作失败');
      }
    } catch (error) {
      console.error('Failed to save anniversary:', error);
      toast.error('网络错误');
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('确定要删除这个纪念日吗？')) {
      return;
    }

    try {
      const token = localStorage.getItem('token');
      const response = await fetch(`/api/anniversaries/${id}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });

      const data = await response.json();
      if (data.success) {
        toast.success('纪念日删除成功');
        loadAnniversaries();
      } else {
        toast.error(data.message || '删除失败');
      }
    } catch (error) {
      console.error('Failed to delete anniversary:', error);
      toast.error('网络错误');
    }
  };

  const handleEdit = (anniversary: Anniversary) => {
    setEditingAnniversary(anniversary);
    setForm({
      title: anniversary.title,
      date: anniversary.date,
      description: anniversary.description || '',
      isCore: anniversary.isCore,
      reminderEnabled: anniversary.reminderEnabled,
      reminderDays: anniversary.reminderDays
    });
    setShowCreateModal(true);
  };

  const resetForm = () => {
    setForm({
      title: '',
      date: '',
      description: '',
      isCore: false,
      reminderEnabled: true,
      reminderDays: 7
    });
  };

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value, type } = e.target;
    setForm(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? (e.target as HTMLInputElement).checked : 
              type === 'number' ? parseInt(value) || 0 : value
    }));
  };

  const filteredAnniversaries = anniversaries.filter(anniversary => {
    if (activeTab === 'core') return anniversary.isCore;
    if (activeTab === 'custom') return !anniversary.isCore;
    return true;
  });

  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    });
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-pink-100 via-purple-50 to-pink-100">
        <Header />
        <div className="flex items-center justify-center min-h-[calc(100vh-4rem)]">
          <Loading type="hearts" message="加载纪念日中..." />
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-pink-100 via-purple-50 to-pink-100 relative">
      {/* 心形漂浮动画 */}
      <div className="floating-hearts"></div>
      
      <Header />

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* 页面标题 */}
        <div className="text-center mb-8">
          <div className="heart-decoration mb-4"></div>
          <h1 className="gradient-text text-3xl font-bold mb-2">纪念日管理</h1>
          <p className="text-gray-600">记录你们的美好时光 💕</p>
        </div>

        {/* 操作栏 */}
        <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center mb-8 space-y-4 sm:space-y-0">
          {/* 标签页 */}
          <div className="romantic-card p-1">
            <button
              onClick={() => setActiveTab('all')}
              className={`px-6 py-3 rounded-xl text-sm font-medium transition-all duration-300 ${
                activeTab === 'all'
                  ? 'bg-gradient-to-r from-pink-500 to-purple-500 text-white shadow-lg transform scale-105'
                  : 'text-gray-600 hover:text-gray-800 hover:bg-gradient-to-r hover:from-pink-50 hover:to-purple-50'
              }`}
            >
              全部纪念日
            </button>
            <button
              onClick={() => setActiveTab('core')}
              className={`px-6 py-3 rounded-xl text-sm font-medium transition-all duration-300 ${
                activeTab === 'core'
                  ? 'bg-gradient-to-r from-pink-500 to-purple-500 text-white shadow-lg transform scale-105'
                  : 'text-gray-600 hover:text-gray-800 hover:bg-gradient-to-r hover:from-pink-50 hover:to-purple-50'
              }`}
            >
              💖 核心纪念日
            </button>
            <button
              onClick={() => setActiveTab('custom')}
              className={`px-6 py-3 rounded-xl text-sm font-medium transition-all duration-300 ${
                activeTab === 'custom'
                  ? 'bg-gradient-to-r from-pink-500 to-purple-500 text-white shadow-lg transform scale-105'
                  : 'text-gray-600 hover:text-gray-800 hover:bg-gradient-to-r hover:from-pink-50 hover:to-purple-50'
              }`}
            >
              🎁 自定义纪念日
            </button>
          </div>

          {/* 添加按钮 */}
          <button
            onClick={() => {
              setEditingAnniversary(null);
              resetForm();
              setShowCreateModal(true);
            }}
            className="romantic-button flex items-center"
          >
            <Plus className="w-5 h-5 mr-2" />
            添加纪念日
          </button>
        </div>

        {/* 纪念日列表 */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {filteredAnniversaries.map((anniversary) => (
            <div key={anniversary.id} className="romantic-card group hover:scale-105 transition-all duration-300">
              <div className="flex items-start justify-between mb-4">
                <div className="flex items-center">
                  {anniversary.isCore ? (
                    <div className="w-10 h-10 bg-gradient-to-r from-red-400 to-pink-500 rounded-full flex items-center justify-center mr-3">
                      <Heart className="w-5 h-5 text-white" />
                    </div>
                  ) : (
                    <div className="w-10 h-10 bg-gradient-to-r from-purple-400 to-pink-500 rounded-full flex items-center justify-center mr-3">
                      <Gift className="w-5 h-5 text-white" />
                    </div>
                  )}
                  <span className={`romantic-tag ${
                    anniversary.isCore ? 'bg-gradient-to-r from-red-100 to-pink-100 text-red-600' : 'bg-gradient-to-r from-purple-100 to-pink-100 text-purple-600'
                  }`}>
                    {anniversary.isCore ? '💖 核心' : '🎁 自定义'}
                  </span>
                </div>
                <div className="flex space-x-2">
                  <button
                    onClick={() => handleEdit(anniversary)}
                    className="p-2 text-gray-400 hover:text-blue-500 hover:bg-blue-50 rounded-lg transition-all duration-200"
                  >
                    <Edit className="w-4 h-4" />
                  </button>
                  <button
                    onClick={() => handleDelete(anniversary.id)}
                    className="p-2 text-gray-400 hover:text-red-500 hover:bg-red-50 rounded-lg transition-all duration-200"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
              
              <h3 className="text-xl font-bold text-gray-800 mb-3 group-hover:text-pink-600 transition-colors duration-200">{anniversary.title}</h3>
              <p className="text-gray-600 mb-3 font-medium">{formatDate(anniversary.date)}</p>
              
              {anniversary.description && (
                <p className="text-sm text-gray-500 mb-4 line-clamp-2">{anniversary.description}</p>
              )}
              
              {anniversary.daysUntil !== undefined && (
                <div className="flex items-center justify-between pt-4 border-t border-pink-100">
                  <span className={`text-sm font-medium ${
                    anniversary.daysUntil === 0 ? 'text-red-500' :
                    anniversary.daysUntil > 0 ? 'text-purple-600' : 'text-gray-500'
                  }`}>
                    {anniversary.daysUntil === 0 ? '🎉 今天' : 
                     anniversary.daysUntil > 0 ? `⏰ ${anniversary.daysUntil}天后` : '📅 已过去'}
                  </span>
                  {anniversary.reminderEnabled && (
                    <span className="romantic-tag bg-gradient-to-r from-green-100 to-emerald-100 text-green-600">
                      🔔 提醒开启
                    </span>
                  )}
                </div>
              )}
            </div>
          ))}
        </div>

        {filteredAnniversaries.length === 0 && (
          <Empty 
            icon="heart"
            message={activeTab === 'all' ? '还没有任何纪念日' : 
                    activeTab === 'core' ? '还没有核心纪念日' : '还没有自定义纪念日'}
            action={{
              text: "添加第一个纪念日",
              onClick: () => {
                setEditingAnniversary(null);
                resetForm();
                setShowCreateModal(true);
              }
            }}
          />
        )}
      </div>

      {/* 创建/编辑模态框 */}
      {showCreateModal && (
        <div className="romantic-modal">
          <div className="romantic-card w-full max-w-md max-h-[90vh] overflow-y-auto">
            <div className="text-center mb-6">
              <div className="heart-decoration mb-4"></div>
              <h3 className="gradient-text text-2xl font-bold">
                {editingAnniversary ? '✏️ 编辑纪念日' : '💕 添加纪念日'}
              </h3>
            </div>
            
            <form onSubmit={handleSubmit} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  标题 *
                </label>
                <input
                  type="text"
                  name="title"
                  value={form.title}
                  onChange={handleInputChange}
                  className="romantic-input"
                  placeholder="请输入纪念日标题"
                  required
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  日期 *
                </label>
                <input
                  type="date"
                  name="date"
                  value={form.date}
                  onChange={handleInputChange}
                  className="romantic-input"
                  required
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  描述
                </label>
                <textarea
                  name="description"
                  value={form.description}
                  onChange={handleInputChange}
                  rows={3}
                  className="romantic-input"
                  placeholder="请输入描述（可选）"
                />
              </div>
              
              <div className="flex items-center">
                <input
                  type="checkbox"
                  id="isCore"
                  name="isCore"
                  checked={form.isCore}
                  onChange={handleInputChange}
                  className="w-4 h-4 text-pink-600 border-gray-300 rounded focus:ring-pink-500"
                />
                <label htmlFor="isCore" className="ml-2 text-sm text-gray-700">
                  设为核心纪念日
                </label>
              </div>
              
              <div className="flex items-center">
                <input
                  type="checkbox"
                  id="reminderEnabled"
                  name="reminderEnabled"
                  checked={form.reminderEnabled}
                  onChange={handleInputChange}
                  className="w-4 h-4 text-pink-600 border-gray-300 rounded focus:ring-pink-500"
                />
                <label htmlFor="reminderEnabled" className="ml-2 text-sm text-gray-700">
                  开启提醒
                </label>
              </div>
              
              {form.reminderEnabled && (
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    提前提醒天数
                  </label>
                  <select
                    name="reminderDays"
                    value={form.reminderDays}
                    onChange={handleInputChange}
                    className="romantic-input"
                  >
                    <option value={1}>1天</option>
                    <option value={3}>3天</option>
                    <option value={7}>7天</option>
                    <option value={14}>14天</option>
                    <option value={30}>30天</option>
                  </select>
                </div>
              )}
              
              <div className="flex space-x-3 pt-4">
                <button
                  type="button"
                  onClick={() => {
                    setShowCreateModal(false);
                    setEditingAnniversary(null);
                    resetForm();
                  }}
                  className="flex-1 px-6 py-3 border-2 border-gray-200 text-gray-600 rounded-xl hover:bg-gray-50 hover:border-gray-300 transition-all duration-200 font-medium"
                >
                  取消
                </button>
                <button
                  type="submit"
                  className="romantic-button flex-1"
                >
                  {editingAnniversary ? '💝 更新' : '💕 创建'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default Anniversaries;