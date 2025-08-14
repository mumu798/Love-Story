import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { CheckSquare, Plus, Search, Filter, Edit, Trash2, Calendar, Clock, Square } from 'lucide-react';
import { toast } from 'sonner';
import Header from '../components/Header';
import Loading from '../components/Loading';
import Empty from '../components/Empty';

interface Todo {
  id: number;
  title: string;
  description?: string;
  priority: 'low' | 'medium' | 'high';
  dueDate?: string;
  completed: boolean;
  userId: number;
  userName: string;
  createdAt: string;
  updatedAt: string;
}

interface TodoForm {
  title: string;
  description: string;
  priority: 'low' | 'medium' | 'high';
  dueDate: string;
}

const priorityOptions = [
  { value: 'low', label: '低优先级', color: 'bg-green-100 text-green-600 border-green-200' },
  { value: 'medium', label: '中优先级', color: 'bg-yellow-100 text-yellow-600 border-yellow-200' },
  { value: 'high', label: '高优先级', color: 'bg-red-100 text-red-600 border-red-200' }
];

const filterOptions = [
  { value: 'all', label: '全部' },
  { value: 'pending', label: '待完成' },
  { value: 'completed', label: '已完成' },
  { value: 'high', label: '高优先级' },
  { value: 'overdue', label: '已逾期' }
];

const Todos: React.FC = () => {
  const [todos, setTodos] = useState<Todo[]>([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [showModal, setShowModal] = useState(false);
  const [editingTodo, setEditingTodo] = useState<Todo | null>(null);
  const [todoForm, setTodoForm] = useState<TodoForm>({
    title: '',
    description: '',
    priority: 'medium',
    dueDate: ''
  });
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedFilter, setSelectedFilter] = useState<string>('all');
  const [currentUser, setCurrentUser] = useState<any>(null);
  const [stats, setStats] = useState<any>(null);
  const navigate = useNavigate();

  useEffect(() => {
    loadCurrentUser();
    loadTodos();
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

  const loadTodos = async () => {
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        navigate('/login');
        return;
      }

      const response = await fetch('/api/todos', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const data = await response.json();
      if (data.success) {
        setTodos(data.data);
      } else {
        toast.error('加载待办事项失败');
      }
    } catch (error) {
      console.error('Failed to load todos:', error);
      toast.error('网络错误');
    } finally {
      setLoading(false);
    }
  };

  const loadStats = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/api/todos/stats', {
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

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!todoForm.title.trim()) {
      toast.error('请输入待办事项标题');
      return;
    }

    setSubmitting(true);
    
    try {
      const token = localStorage.getItem('token');
      const url = editingTodo ? `/api/todos/${editingTodo.id}` : '/api/todos';
      const method = editingTodo ? 'PUT' : 'POST';
      
      const response = await fetch(url, {
        method,
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
          title: todoForm.title.trim(),
          description: todoForm.description.trim() || null,
          priority: todoForm.priority,
          dueDate: todoForm.dueDate || null
        })
      });

      const data = await response.json();
      if (data.success) {
        toast.success(editingTodo ? '待办事项更新成功' : '待办事项创建成功');
        setShowModal(false);
        setEditingTodo(null);
        resetForm();
        loadTodos();
        loadStats();
      } else {
        toast.error(data.message || '操作失败');
      }
    } catch (error) {
      console.error('Failed to submit todo:', error);
      toast.error('网络错误');
    } finally {
      setSubmitting(false);
    }
  };

  const handleEdit = (todo: Todo) => {
    setEditingTodo(todo);
    setTodoForm({
      title: todo.title,
      description: todo.description || '',
      priority: todo.priority,
      dueDate: todo.dueDate ? todo.dueDate.split('T')[0] : ''
    });
    setShowModal(true);
  };

  const handleDelete = async (id: number) => {
    if (!confirm('确定要删除这个待办事项吗？')) {
      return;
    }

    try {
      const token = localStorage.getItem('token');
      const response = await fetch(`/api/todos/${id}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });

      const data = await response.json();
      if (data.success) {
        toast.success('待办事项删除成功');
        loadTodos();
        loadStats();
      } else {
        toast.error(data.message || '删除失败');
      }
    } catch (error) {
      console.error('Failed to delete todo:', error);
      toast.error('网络错误');
    }
  };

  const handleToggleComplete = async (id: number, completed: boolean) => {
    try {
      const token = localStorage.getItem('token');
      const response = await fetch(`/api/todos/${id}/complete`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({ completed: !completed })
      });

      const data = await response.json();
      if (data.success) {
        toast.success(completed ? '标记为未完成' : '标记为已完成');
        loadTodos();
        loadStats();
      } else {
        toast.error(data.message || '操作失败');
      }
    } catch (error) {
      console.error('Failed to toggle todo:', error);
      toast.error('网络错误');
    }
  };

  const resetForm = () => {
    setTodoForm({
      title: '',
      description: '',
      priority: 'medium',
      dueDate: ''
    });
  };

  const handleFormChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setTodoForm(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const isOverdue = (dueDate: string) => {
    if (!dueDate) return false;
    return new Date(dueDate) < new Date();
  };

  const filteredTodos = todos.filter(todo => {
    const matchesSearch = todo.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         (todo.description && todo.description.toLowerCase().includes(searchTerm.toLowerCase()));
    
    let matchesFilter = true;
    switch (selectedFilter) {
      case 'pending':
        matchesFilter = !todo.completed;
        break;
      case 'completed':
        matchesFilter = todo.completed;
        break;
      case 'high':
        matchesFilter = todo.priority === 'high';
        break;
      case 'overdue':
        matchesFilter = !todo.completed && todo.dueDate && isOverdue(todo.dueDate);
        break;
      default:
        matchesFilter = true;
    }
    
    return matchesSearch && matchesFilter;
  });

  const getPriorityInfo = (priority: string) => {
    return priorityOptions.find(option => option.value === priority) || priorityOptions[1];
  };

  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    });
  };

  const formatDueDate = (dateString: string) => {
    const date = new Date(dateString);
    const today = new Date();
    const diffTime = date.getTime() - today.getTime();
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    
    if (diffDays < 0) {
      return `逾期 ${Math.abs(diffDays)} 天`;
    } else if (diffDays === 0) {
      return '今天到期';
    } else if (diffDays === 1) {
      return '明天到期';
    } else {
      return `${diffDays} 天后到期`;
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-pink-100 via-purple-50 to-pink-100">
        <Header />
        <div className="flex items-center justify-center min-h-[calc(100vh-4rem)]">
          <Loading type="hearts" message="加载待办清单中..." />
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
          <h1 className="gradient-text text-3xl font-bold mb-2">待办清单</h1>
          <p className="text-gray-600">记录你们的共同目标 ✅</p>
        </div>

        {/* 统计卡片 */}
        {stats && (
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            <div className="romantic-card hover:scale-105 transition-all duration-300">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-gray-600 mb-1">总任务</p>
                  <p className="text-3xl font-bold gradient-text">{stats.totalTodos}</p>
                </div>
                <div className="p-3 bg-gradient-to-br from-pink-100 to-purple-100 rounded-full">
                  <CheckSquare className="w-8 h-8 text-pink-500" />
                </div>
              </div>
            </div>
            
            <div className="romantic-card hover:scale-105 transition-all duration-300">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-gray-600 mb-1">已完成</p>
                  <p className="text-3xl font-bold text-green-600">{stats.completedTodos}</p>
                </div>
                <div className="p-3 bg-gradient-to-br from-green-100 to-emerald-100 rounded-full">
                  <CheckSquare className="w-8 h-8 text-green-500" />
                </div>
              </div>
            </div>
            
            <div className="romantic-card hover:scale-105 transition-all duration-300">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-gray-600 mb-1">进行中</p>
                  <p className="text-3xl font-bold text-orange-600">{stats.pendingTodos}</p>
                </div>
                <div className="p-3 bg-gradient-to-br from-orange-100 to-yellow-100 rounded-full">
                  <Clock className="w-8 h-8 text-orange-500" />
                </div>
              </div>
            </div>
          </div>
        )}

        {/* 搜索和筛选栏 */}
        <div className="flex flex-col lg:flex-row justify-between items-start lg:items-center mb-8 space-y-4 lg:space-y-0">
          <div className="flex flex-col sm:flex-row space-y-3 sm:space-y-0 sm:space-x-4 flex-1">
            {/* 搜索框 */}
            <div className="relative flex-1 max-w-md">
              <Search className="absolute left-4 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5" />
              <input
                type="text"
                placeholder="搜索待办事项..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                className="romantic-input pl-12"
              />
            </div>
            
            {/* 筛选 */}
            <div className="relative">
              <Filter className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-4 h-4" />
              <select
                value={selectedFilter}
                onChange={(e) => setSelectedFilter(e.target.value)}
                className="romantic-input pl-10 pr-8 appearance-none min-w-[120px]"
              >
                {filterOptions.map(option => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {/* 添加按钮 */}
          <button
            onClick={() => {
              setEditingTodo(null);
              resetForm();
              setShowModal(true);
            }}
            className="romantic-button flex items-center"
          >
            <Plus className="w-5 h-5 mr-2" />
            添加待办
          </button>
        </div>

        {/* 待办列表 */}
        <div className="space-y-4">
          {filteredTodos.map((todo) => {
            const priorityInfo = getPriorityInfo(todo.priority);
            const isOwner = currentUser && currentUser.id === todo.userId;
            const overdue = todo.dueDate && !todo.completed && isOverdue(todo.dueDate);
            
            return (
              <div
                key={todo.id}
                className={`romantic-card hover:scale-[1.02] transition-all duration-300 group ${
                  todo.completed ? 'opacity-75' : ''
                } ${overdue ? 'border-l-4 border-red-500' : ''}`}
              >
                <div className="flex items-start space-x-4">
                  {/* 完成状态 */}
                  <button
                    onClick={() => handleToggleComplete(todo.id, todo.completed)}
                    className={`mt-1 w-6 h-6 rounded-lg border-2 flex items-center justify-center transition-all duration-200 hover:scale-110 ${
                      todo.completed
                        ? 'bg-gradient-to-r from-green-400 to-emerald-500 border-green-400 text-white shadow-lg'
                        : 'border-gray-300 hover:border-pink-400 hover:bg-pink-50'
                    }`}
                  >
                    {todo.completed && (
                      <svg className="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                        <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
                      </svg>
                    )}
                  </button>
                  
                  {/* 内容 */}
                  <div className="flex-1 min-w-0">
                    <div className="flex items-start justify-between">
                      <div className="flex-1">
                        <div className="flex items-center space-x-3 mb-2">
                          <h3 className={`font-semibold text-lg ${todo.completed ? 'text-gray-500 line-through' : 'text-gray-800'}`}>
                            {todo.title}
                          </h3>
                          
                          <span className={`romantic-tag ${priorityInfo.color}`}>
                            {priorityInfo.label}
                          </span>
                        </div>
                        
                        {todo.description && (
                          <p className={`text-sm mb-3 leading-relaxed ${todo.completed ? 'text-gray-400' : 'text-gray-600'}`}>
                            {todo.description}
                          </p>
                        )}
                        
                        <div className="flex items-center space-x-4 mt-2">
                          {/* 截止日期 */}
                          {todo.dueDate && (
                            <span className={`text-xs flex items-center ${
                              overdue ? 'text-red-600' : todo.completed ? 'text-gray-400' : 'text-gray-600'
                            }`}>
                              <Calendar className="w-3 h-3 mr-2" />
                              {overdue ? formatDueDate(todo.dueDate) : formatDate(todo.dueDate)}
                            </span>
                          )}
                          
                          {/* 创建者 */}
                          <span className="text-xs text-gray-500">
                            由 {todo.userName} 创建
                          </span>
                        </div>
                      </div>
                      
                      {/* 操作按钮 */}
                      {isOwner && (
                        <div className="flex space-x-2 ml-4 opacity-0 group-hover:opacity-100 transition-opacity duration-200">
                          <button
                            onClick={() => handleEdit(todo)}
                            className="p-2 text-gray-400 hover:text-pink-500 hover:bg-pink-50 rounded-lg transition-all duration-200"
                          >
                            <Edit className="w-5 h-5" />
                          </button>
                          <button
                            onClick={() => handleDelete(todo.id)}
                            className="p-2 text-gray-400 hover:text-red-500 hover:bg-red-50 rounded-lg transition-all duration-200"
                          >
                            <Trash2 className="w-5 h-5" />
                          </button>
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              </div>
            );
          })}
        </div>

        {filteredTodos.length === 0 && (
          <Empty 
            icon="heart"
            message={searchTerm || selectedFilter !== 'all' ? '没有找到匹配的待办事项' : '还没有任何待办事项'}
            action={{
              text: "添加第一个待办",
              onClick: () => {
                setEditingTodo(null);
                resetForm();
                setShowModal(true);
              }
            }}
          />
        )}
      </div>

      {/* 创建/编辑模态框 */}
      {showModal && (
        <div className="romantic-modal">
          <div className="romantic-card w-full max-w-md">
            <div className="text-center mb-6">
              <div className="heart-decoration mb-4"></div>
              <h3 className="gradient-text text-2xl font-bold">
                {editingTodo ? '✏️ 编辑待办事项' : '➕ 添加待办事项'}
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
                  value={todoForm.title}
                  onChange={handleFormChange}
                  className="romantic-input"
                  placeholder="输入待办事项标题"
                  required
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  描述
                </label>
                <textarea
                  name="description"
                  value={todoForm.description}
                  onChange={handleFormChange}
                  rows={3}
                  className="romantic-input"
                  placeholder="添加描述（可选）"
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  优先级
                </label>
                <select
                  name="priority"
                  value={todoForm.priority}
                  onChange={handleFormChange}
                  className="romantic-input"
                >
                  {priorityOptions.map(option => (
                    <option key={option.value} value={option.value}>
                      {option.label}
                    </option>
                  ))}
                </select>
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  截止日期
                </label>
                <input
                  type="date"
                  name="dueDate"
                  value={todoForm.dueDate}
                  onChange={handleFormChange}
                  className="romantic-input"
                />
              </div>
              
              <div className="flex space-x-3 pt-4">
                <button
                  type="button"
                  onClick={() => {
                    setShowModal(false);
                    setEditingTodo(null);
                    resetForm();
                  }}
                  className="flex-1 px-6 py-3 border-2 border-gray-200 text-gray-600 rounded-xl hover:bg-gray-50 hover:border-gray-300 transition-all duration-200 font-medium"
                  disabled={submitting}
                >
                  取消
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  className="romantic-button flex-1"
                >
                  {submitting ? '保存中...' : (editingTodo ? '✏️ 更新' : '➕ 添加')}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default Todos;