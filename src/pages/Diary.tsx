import React, { useState, useEffect } from 'react';
import { BookOpen, Plus, Edit, Trash2, Heart, MessageCircle, Search, Filter, ThumbsUp } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'sonner';
import Header from '../components/Header';
import Loading from '../components/Loading';
import Empty from '../components/Empty';

interface DiaryEntry {
  id: number;
  title: string;
  content: string;
  mood: string;
  isPublic: boolean;
  authorId: number;
  authorName: string;
  createdAt: string;
  updatedAt: string;
  likesCount: number;
  commentsCount: number;
  isLiked?: boolean;
}

interface CreateDiaryForm {
  title: string;
  content: string;
  mood: string;
  isPublic: boolean;
}

const moodOptions = [
  { value: 'happy', label: '开心', emoji: '😊', color: 'text-yellow-500' },
  { value: 'love', label: '甜蜜', emoji: '😍', color: 'text-pink-500' },
  { value: 'excited', label: '兴奋', emoji: '🤩', color: 'text-orange-500' },
  { value: 'peaceful', label: '平静', emoji: '😌', color: 'text-blue-500' },
  { value: 'thoughtful', label: '思考', emoji: '🤔', color: 'text-purple-500' },
  { value: 'sad', label: '难过', emoji: '😢', color: 'text-gray-500' },
  { value: 'angry', label: '生气', emoji: '😠', color: 'text-red-500' },
  { value: 'worried', label: '担心', emoji: '😰', color: 'text-indigo-500' }
];

const Diary: React.FC = () => {
  const [diaries, setDiaries] = useState<DiaryEntry[]>([]);
  const [loading, setLoading] = useState(true);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [editingDiary, setEditingDiary] = useState<DiaryEntry | null>(null);
  const [form, setForm] = useState<CreateDiaryForm>({
    title: '',
    content: '',
    mood: 'happy',
    isPublic: true
  });
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedMood, setSelectedMood] = useState<string>('');
  const [currentUser, setCurrentUser] = useState<any>(null);
  const navigate = useNavigate();

  useEffect(() => {
    loadCurrentUser();
    loadDiaries();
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

  const loadDiaries = async () => {
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        navigate('/login');
        return;
      }

      const response = await fetch('/api/diaries', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const data = await response.json();
      if (data.success) {
        setDiaries(data.data);
      } else {
        toast.error('加载日记失败');
      }
    } catch (error) {
      console.error('Failed to load diaries:', error);
      toast.error('网络错误');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!form.title || !form.content) {
      toast.error('请填写标题和内容');
      return;
    }

    try {
      const token = localStorage.getItem('token');
      const url = editingDiary ? `/api/diaries/${editingDiary.id}` : '/api/diaries';
      const method = editingDiary ? 'PUT' : 'POST';
      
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
        toast.success(editingDiary ? '日记更新成功' : '日记发布成功');
        setShowCreateModal(false);
        setEditingDiary(null);
        resetForm();
        loadDiaries();
      } else {
        toast.error(data.message || '操作失败');
      }
    } catch (error) {
      console.error('Failed to save diary:', error);
      toast.error('网络错误');
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('确定要删除这篇日记吗？')) {
      return;
    }

    try {
      const token = localStorage.getItem('token');
      const response = await fetch(`/api/diaries/${id}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });

      const data = await response.json();
      if (data.success) {
        toast.success('日记删除成功');
        loadDiaries();
      } else {
        toast.error(data.message || '删除失败');
      }
    } catch (error) {
      console.error('Failed to delete diary:', error);
      toast.error('网络错误');
    }
  };

  const handleLike = async (id: number) => {
    try {
      const token = localStorage.getItem('token');
      const response = await fetch(`/api/interactions`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
          type: 'like',
          targetType: 'diary',
          targetId: id
        })
      });

      const data = await response.json();
      if (data.success) {
        loadDiaries(); // 重新加载以更新点赞状态
      }
    } catch (error) {
      console.error('Failed to like diary:', error);
      toast.error('点赞失败');
    }
  };

  const handleEdit = (diary: DiaryEntry) => {
    setEditingDiary(diary);
    setForm({
      title: diary.title,
      content: diary.content,
      mood: diary.mood,
      isPublic: diary.isPublic
    });
    setShowCreateModal(true);
  };

  const resetForm = () => {
    setForm({
      title: '',
      content: '',
      mood: 'happy',
      isPublic: true
    });
  };

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value, type } = e.target;
    setForm(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? (e.target as HTMLInputElement).checked : value
    }));
  };

  const filteredDiaries = diaries.filter(diary => {
    const matchesSearch = diary.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         diary.content.toLowerCase().includes(searchTerm.toLowerCase());
    const matchesMood = !selectedMood || diary.mood === selectedMood;
    return matchesSearch && matchesMood;
  });

  const getMoodInfo = (mood: string) => {
    return moodOptions.find(option => option.value === mood) || moodOptions[0];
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
          <Loading type="hearts" message="加载情感日记中..." />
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
          <h1 className="gradient-text text-3xl font-bold mb-2">情感日记</h1>
          <p className="text-gray-600">记录你们的点点滴滴 💝</p>
        </div>

        {/* 搜索和筛选栏 */}
        <div className="flex flex-col lg:flex-row justify-between items-start lg:items-center mb-8 space-y-4 lg:space-y-0">
          <div className="flex flex-col sm:flex-row space-y-3 sm:space-y-0 sm:space-x-4 flex-1">
            {/* 搜索框 */}
            <div className="relative flex-1 max-w-md">
              <Search className="absolute left-4 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5" />
              <input
                type="text"
                placeholder="搜索日记内容..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                className="romantic-input pl-12"
              />
            </div>
            
            {/* 心情筛选 */}
            <select
              value={selectedMood}
              onChange={(e) => setSelectedMood(e.target.value)}
              className="romantic-input min-w-[140px]"
            >
              <option value="">全部心情</option>
              {moodOptions.map(mood => (
                <option key={mood.value} value={mood.value}>
                  {mood.emoji} {mood.label}
                </option>
              ))}
            </select>
          </div>

          {/* 发布按钮 */}
          <button
            onClick={() => {
              setEditingDiary(null);
              resetForm();
              setShowCreateModal(true);
            }}
            className="romantic-button flex items-center"
          >
            <Plus className="w-5 h-5 mr-2" />
            发布日记
          </button>
        </div>

        {/* 日记列表 */}
        <div className="space-y-6">
          {filteredDiaries.map((diary) => {
            const moodInfo = getMoodInfo(diary.mood);
            const isOwner = currentUser && currentUser.id === diary.authorId;
            
            return (
              <div key={diary.id} className="romantic-card group hover:scale-[1.02] transition-all duration-300">
                {/* 日记头部 */}
                <div className="flex items-start justify-between mb-6">
                  <div className="flex items-center space-x-4">
                    <div className="w-12 h-12 bg-gradient-to-r from-pink-400 to-purple-500 rounded-full flex items-center justify-center text-white font-bold text-lg shadow-lg">
                      {diary.authorName.charAt(0)}
                    </div>
                    <div>
                      <h3 className="font-bold text-gray-800 text-lg group-hover:text-pink-600 transition-colors duration-200">{diary.authorName}</h3>
                      <p className="text-sm text-gray-500 font-medium">{formatDate(diary.createdAt)}</p>
                    </div>
                    <div className={`romantic-tag bg-gradient-to-r from-pink-100 to-purple-100 text-pink-600`}>
                      <span className="text-lg">{moodInfo.emoji}</span>
                      <span className="text-sm font-medium">{moodInfo.label}</span>
                    </div>
                  </div>
                  
                  {isOwner && (
                    <div className="flex space-x-2">
                      <button
                        onClick={() => handleEdit(diary)}
                        className="p-2 text-gray-400 hover:text-blue-500 hover:bg-blue-50 rounded-lg transition-all duration-200"
                      >
                        <Edit className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => handleDelete(diary.id)}
                        className="p-2 text-gray-400 hover:text-red-500 hover:bg-red-50 rounded-lg transition-all duration-200"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  )}
                </div>
                
                {/* 日记内容 */}
                <h2 className="text-xl font-semibold text-gray-800 mb-3">{diary.title}</h2>
                <div className="text-gray-700 leading-relaxed whitespace-pre-wrap text-base mb-6">{diary.content}</div>
                
                {/* 互动区域 */}
                <div className="flex items-center justify-between pt-4 border-t border-pink-100">
                  <div className="flex items-center space-x-4">
                    <button
                      onClick={() => handleLike(diary.id)}
                      className={`heart-button flex items-center space-x-2 px-4 py-2 rounded-xl transition-all duration-300 ${
                        diary.isLiked
                          ? 'bg-gradient-to-r from-red-100 to-pink-100 text-red-600 shadow-md transform scale-105'
                          : 'text-gray-500 hover:bg-gradient-to-r hover:from-pink-50 hover:to-purple-50 hover:text-pink-600'
                      }`}
                    >
                      <ThumbsUp className={`w-5 h-5 ${diary.isLiked ? 'fill-current' : ''}`} />
                      <span className="font-medium">{diary.likesCount}</span>
                    </button>
                    <div className="text-sm text-gray-400 font-medium">
                      💬 {diary.commentsCount}
                    </div>
                  </div>
                  
                  <div className="flex items-center space-x-2">
                    {!diary.isPublic && (
                      <span className="text-xs text-orange-600 bg-orange-100 px-2 py-1 rounded-full">
                        私密
                      </span>
                    )}
                    {diary.updatedAt !== diary.createdAt && (
                      <span className="text-xs text-gray-400">
                        已编辑
                      </span>
                    )}
                  </div>
                </div>
              </div>
            );
          })}
        </div>

        {filteredDiaries.length === 0 && (
          <Empty 
            icon="heart"
            message={searchTerm || selectedMood ? '没有找到匹配的日记' : '还没有任何日记'}
            action={{
              text: "发布第一篇日记",
              onClick: () => {
                setEditingDiary(null);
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
          <div className="romantic-card w-full max-w-2xl max-h-[90vh] overflow-y-auto">
            <div className="text-center mb-6">
              <div className="heart-decoration mb-4"></div>
              <h3 className="gradient-text text-2xl font-bold">
                {editingDiary ? '✏️ 编辑日记' : '💝 发布日记'}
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
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-pink-500 focus:border-transparent"
                  placeholder="请输入日记标题"
                  required
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  心情
                </label>
                <select
                  name="mood"
                  value={form.mood}
                  onChange={handleInputChange}
                  className="romantic-input"
                >
                  {moodOptions.map(mood => (
                    <option key={mood.value} value={mood.value}>
                      {mood.emoji} {mood.label}
                    </option>
                  ))}
                </select>
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  内容 *
                </label>
                <textarea
                  name="content"
                  value={form.content}
                  onChange={handleInputChange}
                  rows={8}
                  className="romantic-input"
                  placeholder="记录下此刻的心情和想法..."
                  required
                />
              </div>
              
              <div className="flex items-center">
                <input
                  type="checkbox"
                  id="isPublic"
                  name="isPublic"
                  checked={form.isPublic}
                  onChange={handleInputChange}
                  className="w-4 h-4 text-pink-600 border-gray-300 rounded focus:ring-pink-500"
                />
                <label htmlFor="isPublic" className="ml-2 text-sm text-gray-700">
                  对伴侣可见（取消勾选为私密日记）
                </label>
              </div>
              
              <div className="flex space-x-3 pt-4">
                <button
                  type="button"
                  onClick={() => {
                    setShowCreateModal(false);
                    setEditingDiary(null);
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
                  {editingDiary ? '💝 更新' : '💕 发布'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default Diary;