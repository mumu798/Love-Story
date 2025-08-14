import React, { useState, useEffect } from 'react';
import { Settings as SettingsIcon, ArrowLeft, User, Shield, Database, Palette, Download, Trash2, Save, Eye, EyeOff } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'sonner';
import Header from '../components/Header';
import Loading from '../components/Loading';

interface SystemSettings {
  backgroundTheme: string;
  enableNotifications: boolean;
  autoBackup: boolean;
  dataRetentionDays: number;
  privacyMode: boolean;
}

interface UserProfile {
  id: number;
  username: string;
  displayName: string;
  role: string;
  createdAt: string;
}

interface SystemStats {
  totalUsers: number;
  totalDiaries: number;
  totalPhotos: number;
  totalAnniversaries: number;
  totalTodos: number;
  totalInteractions: number;
  databaseSize: string;
  lastBackup: string;
}

const Settings: React.FC = () => {
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [settings, setSettings] = useState<SystemSettings>({
    backgroundTheme: 'pink',
    enableNotifications: true,
    autoBackup: true,
    dataRetentionDays: 365,
    privacyMode: false
  });
  const [userProfile, setUserProfile] = useState<UserProfile | null>(null);
  const [systemStats, setSystemStats] = useState<SystemStats | null>(null);
  const [showPasswordModal, setShowPasswordModal] = useState(false);
  const [passwordForm, setPasswordForm] = useState({
    currentPassword: '',
    newPassword: '',
    confirmPassword: ''
  });
  const [showCurrentPassword, setShowCurrentPassword] = useState(false);
  const [showNewPassword, setShowNewPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [activeTab, setActiveTab] = useState<'profile' | 'appearance' | 'privacy' | 'data'>('profile');
  const navigate = useNavigate();

  useEffect(() => {
    loadUserProfile();
    loadSystemSettings();
    loadSystemStats();
  }, []);

  const loadUserProfile = async () => {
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
        setUserProfile(data.data);
      }
    } catch (error) {
      console.error('Failed to load user profile:', error);
    }
  };

  const loadSystemSettings = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/api/system/settings', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const data = await response.json();
      if (data.success) {
        setSettings(data.data);
      }
    } catch (error) {
      console.error('Failed to load system settings:', error);
    } finally {
      setLoading(false);
    }
  };

  const loadSystemStats = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/api/system/stats', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const data = await response.json();
      if (data.success) {
        setSystemStats(data.data);
      }
    } catch (error) {
      console.error('Failed to load system stats:', error);
    }
  };

  const handleSettingsChange = (key: keyof SystemSettings, value: any) => {
    setSettings(prev => ({
      ...prev,
      [key]: value
    }));
  };

  const handleSaveSettings = async () => {
    setSubmitting(true);
    
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/api/system/settings', {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify(settings)
      });

      const data = await response.json();
      if (data.success) {
        toast.success('设置保存成功');
      } else {
        toast.error(data.message || '保存失败');
      }
    } catch (error) {
      console.error('Failed to save settings:', error);
      toast.error('网络错误');
    } finally {
      setSubmitting(false);
    }
  };

  const handleChangePassword = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (passwordForm.newPassword !== passwordForm.confirmPassword) {
      toast.error('新密码和确认密码不匹配');
      return;
    }

    if (passwordForm.newPassword.length < 6) {
      toast.error('新密码长度至少6位');
      return;
    }

    setSubmitting(true);
    
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/api/users/password', {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
          currentPassword: passwordForm.currentPassword,
          newPassword: passwordForm.newPassword
        })
      });

      const data = await response.json();
      if (data.success) {
        toast.success('密码修改成功');
        setShowPasswordModal(false);
        setPasswordForm({
          currentPassword: '',
          newPassword: '',
          confirmPassword: ''
        });
      } else {
        toast.error(data.message || '密码修改失败');
      }
    } catch (error) {
      console.error('Failed to change password:', error);
      toast.error('网络错误');
    } finally {
      setSubmitting(false);
    }
  };

  const handleBackupData = async () => {
    setSubmitting(true);
    
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/api/system/backup', {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });

      if (response.ok) {
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.style.display = 'none';
        a.href = url;
        a.download = `couple-website-backup-${new Date().toISOString().split('T')[0]}.zip`;
        document.body.appendChild(a);
        a.click();
        window.URL.revokeObjectURL(url);
        document.body.removeChild(a);
        toast.success('数据备份成功');
        loadSystemStats();
      } else {
        const data = await response.json();
        toast.error(data.message || '备份失败');
      }
    } catch (error) {
      console.error('Failed to backup data:', error);
      toast.error('网络错误');
    } finally {
      setSubmitting(false);
    }
  };

  const handleCleanupData = async () => {
    if (!confirm('确定要清理过期数据吗？此操作不可撤销。')) {
      return;
    }

    setSubmitting(true);
    
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/api/system/cleanup', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
          retentionDays: settings.dataRetentionDays
        })
      });

      const data = await response.json();
      if (data.success) {
        toast.success('数据清理完成');
        loadSystemStats();
      } else {
        toast.error(data.message || '清理失败');
      }
    } catch (error) {
      console.error('Failed to cleanup data:', error);
      toast.error('网络错误');
    } finally {
      setSubmitting(false);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    navigate('/login');
    toast.success('已退出登录');
  };

  const formatDate = (dateString: string) => {
    if (!dateString) return '从未';
    const date = new Date(dateString);
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const getRoleDisplayName = (role: string) => {
    switch (role) {
      case 'boyfriend':
        return '男朋友';
      case 'girlfriend':
        return '女朋友';
      default:
        return role;
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-pink-100 via-purple-50 to-pink-100">
        <Header />
        <div className="flex items-center justify-center min-h-[calc(100vh-4rem)]">
          <Loading type="hearts" message="加载设置中..." />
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
          <h1 className="gradient-text text-3xl font-bold mb-2">系统设置</h1>
          <p className="text-gray-600">个性化你们的专属空间 ⚙️</p>
        </div>
        {/* 设置选项卡 */}
        <div className="flex space-x-1 mb-6 bg-white/50 backdrop-blur-sm rounded-xl p-1">
          <button
            onClick={() => setActiveTab('profile')}
            className={`flex-1 flex items-center justify-center px-4 py-2 rounded-lg transition-all duration-200 ${
              activeTab === 'profile'
                ? 'bg-white shadow-lg text-pink-600'
                : 'text-gray-600 hover:text-pink-600'
            }`}
          >
            <User className="w-4 h-4 mr-2" />
            个人资料
          </button>
          <button
            onClick={() => setActiveTab('appearance')}
            className={`flex-1 flex items-center justify-center px-4 py-2 rounded-lg transition-all duration-200 ${
              activeTab === 'appearance'
                ? 'bg-white shadow-lg text-purple-600'
                : 'text-gray-600 hover:text-purple-600'
            }`}
          >
            <Palette className="w-4 h-4 mr-2" />
            外观设置
          </button>
          <button
            onClick={() => setActiveTab('privacy')}
            className={`flex-1 flex items-center justify-center px-4 py-2 rounded-lg transition-all duration-200 ${
              activeTab === 'privacy'
                ? 'bg-white shadow-lg text-blue-600'
                : 'text-gray-600 hover:text-blue-600'
            }`}
          >
            <Shield className="w-4 h-4 mr-2" />
            隐私安全
          </button>
          <button
            onClick={() => setActiveTab('data')}
            className={`flex-1 flex items-center justify-center px-4 py-2 rounded-lg transition-all duration-200 ${
              activeTab === 'data'
                ? 'bg-white shadow-lg text-green-600'
                : 'text-gray-600 hover:text-green-600'
            }`}
          >
            <Database className="w-4 h-4 mr-2" />
            数据管理
          </button>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* 左侧：设置内容 */}
          <div className="lg:col-span-2 space-y-6">
            {activeTab === 'profile' && userProfile && (
              <div className="bg-white/80 backdrop-blur-sm rounded-xl p-6 shadow-lg">
                <h3 className="text-lg font-semibold text-gray-800 mb-4">个人资料</h3>
                
                <div className="space-y-4">
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-1">
                        用户名
                      </label>
                      <input
                        type="text"
                        value={userProfile.username}
                        disabled
                        className="w-full px-3 py-2 border border-gray-300 rounded-lg bg-gray-50 text-gray-500"
                      />
                    </div>
                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-1">
                        角色
                      </label>
                      <input
                        type="text"
                        value={getRoleDisplayName(userProfile.role)}
                        disabled
                        className="w-full px-3 py-2 border border-gray-300 rounded-lg bg-gray-50 text-gray-500"
                      />
                    </div>
                  </div>
                  
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">
                      昵称
                    </label>
                    <input
                      type="text"
                      value={userProfile.displayName}
                      disabled
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg bg-gray-50 text-gray-500"
                    />
                  </div>
                  
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">
                      注册时间
                    </label>
                    <input
                      type="text"
                      value={formatDate(userProfile.createdAt)}
                      disabled
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg bg-gray-50 text-gray-500"
                    />
                  </div>
                  
                  <div className="flex space-x-3 pt-4">
                    <button
                      onClick={() => setShowPasswordModal(true)}
                      className="px-4 py-2 bg-gradient-to-r from-blue-500 to-blue-600 text-white rounded-lg hover:from-blue-600 hover:to-blue-700 transition-all duration-200"
                    >
                      修改密码
                    </button>
                    <button
                      onClick={handleLogout}
                      className="px-4 py-2 bg-gradient-to-r from-red-500 to-red-600 text-white rounded-lg hover:from-red-600 hover:to-red-700 transition-all duration-200"
                    >
                      退出登录
                    </button>
                  </div>
                </div>
              </div>
            )}

            {activeTab === 'appearance' && (
              <div className="bg-white/80 backdrop-blur-sm rounded-xl p-6 shadow-lg">
                <h3 className="text-lg font-semibold text-gray-800 mb-4">外观设置</h3>
                
                <div className="space-y-4">
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                      背景主题
                    </label>
                    <div className="grid grid-cols-3 gap-3">
                      <button
                        onClick={() => handleSettingsChange('backgroundTheme', 'pink')}
                        className={`p-3 rounded-lg border-2 transition-all duration-200 ${
                          settings.backgroundTheme === 'pink'
                            ? 'border-pink-500 bg-pink-50'
                            : 'border-gray-200 hover:border-pink-300'
                        }`}
                      >
                        <div className="w-full h-8 bg-gradient-to-r from-pink-200 to-pink-300 rounded mb-2"></div>
                        <p className="text-sm text-gray-700">粉色系</p>
                      </button>
                      <button
                        onClick={() => handleSettingsChange('backgroundTheme', 'purple')}
                        className={`p-3 rounded-lg border-2 transition-all duration-200 ${
                          settings.backgroundTheme === 'purple'
                            ? 'border-purple-500 bg-purple-50'
                            : 'border-gray-200 hover:border-purple-300'
                        }`}
                      >
                        <div className="w-full h-8 bg-gradient-to-r from-purple-200 to-purple-300 rounded mb-2"></div>
                        <p className="text-sm text-gray-700">紫色系</p>
                      </button>
                      <button
                        onClick={() => handleSettingsChange('backgroundTheme', 'gradient')}
                        className={`p-3 rounded-lg border-2 transition-all duration-200 ${
                          settings.backgroundTheme === 'gradient'
                            ? 'border-pink-500 bg-pink-50'
                            : 'border-gray-200 hover:border-pink-300'
                        }`}
                      >
                        <div className="w-full h-8 bg-gradient-to-r from-pink-200 via-purple-200 to-pink-200 rounded mb-2"></div>
                        <p className="text-sm text-gray-700">渐变色</p>
                      </button>
                    </div>
                  </div>
                  
                  <div className="flex items-center justify-between">
                    <div>
                      <label className="block text-sm font-medium text-gray-700">
                        启用通知
                      </label>
                      <p className="text-sm text-gray-500">接收纪念日和待办事项提醒</p>
                    </div>
                    <button
                      onClick={() => handleSettingsChange('enableNotifications', !settings.enableNotifications)}
                      className={`relative inline-flex h-6 w-11 items-center rounded-full transition-colors duration-200 ${
                        settings.enableNotifications ? 'bg-pink-500' : 'bg-gray-300'
                      }`}
                    >
                      <span
                        className={`inline-block h-4 w-4 transform rounded-full bg-white transition-transform duration-200 ${
                          settings.enableNotifications ? 'translate-x-6' : 'translate-x-1'
                        }`}
                      />
                    </button>
                  </div>
                </div>
                
                <div className="flex justify-end pt-4">
                  <button
                    onClick={handleSaveSettings}
                    disabled={submitting}
                    className="px-4 py-2 bg-gradient-to-r from-pink-500 to-pink-600 text-white rounded-lg hover:from-pink-600 hover:to-pink-700 transition-all duration-200 disabled:opacity-50 disabled:cursor-not-allowed flex items-center"
                  >
                    <Save className="w-4 h-4 mr-2" />
                    {submitting ? '保存中...' : '保存设置'}
                  </button>
                </div>
              </div>
            )}

            {activeTab === 'privacy' && (
              <div className="romantic-card">
                <div className="flex items-center mb-6">
                  <div className="p-3 bg-gradient-to-br from-green-100 to-emerald-100 rounded-full mr-4">
                    <Shield className="w-6 h-6 text-green-500" />
                  </div>
                  <h3 className="gradient-text text-2xl font-bold">隐私安全</h3>
                </div>
                
                <div className="space-y-6">
                  <div className="flex items-center justify-between p-4 bg-gradient-to-r from-green-50 to-emerald-50 rounded-xl border border-green-100">
                    <div>
                      <h4 className="font-semibold text-gray-800 mb-1">🔒 隐私模式</h4>
                      <p className="text-sm text-gray-600">启用后将隐藏敏感信息</p>
                    </div>
                    <button
                      onClick={() => handleSettingsChange('privacyMode', !settings.privacyMode)}
                      className={`relative inline-flex h-6 w-12 items-center rounded-full transition-colors duration-200 ${
                        settings.privacyMode ? 'bg-gradient-to-r from-green-500 to-emerald-500' : 'bg-gray-300'
                      }`}
                    >
                      <span
                        className={`inline-block h-5 w-5 transform rounded-full bg-white transition-transform duration-200 ${
                          settings.privacyMode ? 'translate-x-6' : 'translate-x-1'
                        }`}
                      />
                    </button>
                  </div>
                  
                  <div className="flex items-center justify-between p-4 bg-gradient-to-r from-blue-50 to-cyan-50 rounded-xl border border-blue-100">
                    <div>
                      <h4 className="font-semibold text-gray-800 mb-1">💾 自动备份</h4>
                      <p className="text-sm text-gray-600">定期自动备份数据</p>
                    </div>
                    <button
                      onClick={() => handleSettingsChange('autoBackup', !settings.autoBackup)}
                      className={`relative inline-flex h-6 w-12 items-center rounded-full transition-colors duration-200 ${
                        settings.autoBackup ? 'bg-gradient-to-r from-blue-500 to-cyan-500' : 'bg-gray-300'
                      }`}
                    >
                      <span
                        className={`inline-block h-5 w-5 transform rounded-full bg-white transition-transform duration-200 ${
                          settings.autoBackup ? 'translate-x-6' : 'translate-x-1'
                        }`}
                      />
                    </button>
                  </div>
                  
                  <div className="p-4 bg-gradient-to-r from-purple-50 to-violet-50 rounded-xl border border-purple-100">
                    <div className="flex items-center justify-between">
                      <div>
                        <h4 className="font-semibold text-gray-800 mb-1">⏰ 数据保留天数</h4>
                        <p className="text-sm text-gray-600">设置数据自动清理周期</p>
                      </div>
                      <select
                        value={settings.dataRetentionDays}
                        onChange={(e) => handleSettingsChange('dataRetentionDays', parseInt(e.target.value))}
                        className="romantic-input w-auto min-w-[140px]"
                      >
                        <option value={30}>30天 📅</option>
                        <option value={90}>90天 📅</option>
                        <option value={180}>180天 📅</option>
                        <option value={365}>1年 📅</option>
                        <option value={730}>2年 📅</option>
                        <option value={-1}>永久保留 ♾️</option>
                      </select>
                    </div>
                    <p className="text-sm text-gray-500 mt-2">超过此时间的数据将被自动清理</p>
                  </div>
                </div>
                
                <div className="flex justify-end pt-6">
                  <button
                    onClick={handleSaveSettings}
                    disabled={submitting}
                    className="romantic-button flex items-center"
                  >
                    <Save className="w-4 h-4 mr-2" />
                    {submitting ? '保存中...' : '💾 保存设置'}
                  </button>
                </div>
              </div>
            )}

            {activeTab === 'data' && (
              <div className="romantic-card">
                <div className="flex items-center mb-6">
                  <div className="p-3 bg-gradient-to-br from-blue-100 to-indigo-100 rounded-full mr-4">
                    <Database className="w-6 h-6 text-blue-500" />
                  </div>
                  <h3 className="gradient-text text-2xl font-bold">数据管理</h3>
                </div>
                
                {systemStats && (
                  <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-8">
                    <div className="p-6 bg-gradient-to-br from-blue-50 to-indigo-50 rounded-xl border border-blue-100 text-center transform hover:scale-105 transition-all duration-300">
                      <div className="text-3xl mb-2">👥</div>
                      <h4 className="text-sm font-semibold text-blue-700 mb-2">总用户数</h4>
                      <p className="text-3xl font-bold bg-gradient-to-r from-blue-600 to-indigo-600 bg-clip-text text-transparent">{systemStats.totalUsers}</p>
                    </div>
                    <div className="p-6 bg-gradient-to-br from-green-50 to-emerald-50 rounded-xl border border-green-100 text-center transform hover:scale-105 transition-all duration-300">
                      <div className="text-3xl mb-2">📖</div>
                      <h4 className="text-sm font-semibold text-green-700 mb-2">总日记数</h4>
                      <p className="text-3xl font-bold bg-gradient-to-r from-green-600 to-emerald-600 bg-clip-text text-transparent">{systemStats.totalDiaries}</p>
                    </div>
                    <div className="p-6 bg-gradient-to-br from-purple-50 to-violet-50 rounded-xl border border-purple-100 text-center transform hover:scale-105 transition-all duration-300">
                      <div className="text-3xl mb-2">📸</div>
                      <h4 className="text-sm font-semibold text-purple-700 mb-2">总照片数</h4>
                      <p className="text-3xl font-bold bg-gradient-to-r from-purple-600 to-violet-600 bg-clip-text text-transparent">{systemStats.totalPhotos}</p>
                    </div>
                  </div>
                )}
                
                <div className="space-y-4">
                  <div className="flex items-center justify-between p-6 bg-gradient-to-r from-green-50 to-emerald-50 rounded-xl border border-green-100">
                    <div>
                      <h4 className="font-semibold text-green-800 mb-1">💾 备份数据</h4>
                      <p className="text-sm text-green-600">导出所有数据到本地文件</p>
                    </div>
                    <button
                      onClick={handleBackupData}
                      disabled={submitting}
                      className="romantic-button flex items-center"
                    >
                      <Download className="w-4 h-4 mr-2" />
                      {submitting ? '备份中...' : '立即备份'}
                    </button>
                  </div>
                  
                  <div className="flex items-center justify-between p-6 bg-gradient-to-r from-red-50 to-pink-50 rounded-xl border border-red-100">
                    <div>
                      <h4 className="font-semibold text-red-800 mb-1">🗑️ 清理数据</h4>
                      <p className="text-sm text-red-600">清理过期和无用的数据</p>
                    </div>
                    <button
                      onClick={handleCleanupData}
                      disabled={submitting}
                      className="px-6 py-3 bg-gradient-to-r from-red-400 to-pink-400 text-white rounded-xl hover:from-red-500 hover:to-pink-500 transform hover:scale-105 transition-all duration-300 shadow-lg hover:shadow-xl disabled:opacity-50 disabled:transform-none font-semibold flex items-center"
                    >
                      <Trash2 className="w-4 h-4 mr-2" />
                      {submitting ? '清理中...' : '清理数据'}
                    </button>
                  </div>
                </div>
              </div>
            )}
          </div>

          {/* 右侧：系统统计 */}
          <div className="space-y-6">
            {systemStats && (
              <div className="bg-white/80 backdrop-blur-sm rounded-xl p-6 shadow-lg">
                <h3 className="text-lg font-semibold text-gray-800 mb-4">系统统计</h3>
                
                <div className="space-y-3">
                  <div className="flex justify-between">
                    <span className="text-gray-600">用户数量</span>
                    <span className="font-semibold">{systemStats.totalUsers}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-gray-600">日记数量</span>
                    <span className="font-semibold">{systemStats.totalDiaries}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-gray-600">照片数量</span>
                    <span className="font-semibold">{systemStats.totalPhotos}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-gray-600">纪念日数量</span>
                    <span className="font-semibold">{systemStats.totalAnniversaries}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-gray-600">待办事项</span>
                    <span className="font-semibold">{systemStats.totalTodos}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-gray-600">互动记录</span>
                    <span className="font-semibold">{systemStats.totalInteractions}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-gray-600">数据库大小</span>
                    <span className="font-semibold">{systemStats.databaseSize}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-gray-600">最后备份</span>
                    <span className="font-semibold text-sm">{formatDate(systemStats.lastBackup)}</span>
                  </div>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* 修改密码模态框 */}
      {showPasswordModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-2xl p-6 w-full max-w-md">
            <h3 className="text-xl font-semibold text-gray-800 mb-4">修改密码</h3>
            
            <form onSubmit={handleChangePassword} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  当前密码
                </label>
                <div className="relative">
                  <input
                    type={showCurrentPassword ? 'text' : 'password'}
                    value={passwordForm.currentPassword}
                    onChange={(e) => setPasswordForm(prev => ({ ...prev, currentPassword: e.target.value }))}
                    className="w-full px-3 py-2 pr-10 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    required
                  />
                  <button
                    type="button"
                    onClick={() => setShowCurrentPassword(!showCurrentPassword)}
                    className="absolute inset-y-0 right-0 pr-3 flex items-center"
                  >
                    {showCurrentPassword ? (
                      <EyeOff className="w-4 h-4 text-gray-400" />
                    ) : (
                      <Eye className="w-4 h-4 text-gray-400" />
                    )}
                  </button>
                </div>
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  新密码
                </label>
                <div className="relative">
                  <input
                    type={showNewPassword ? 'text' : 'password'}
                    value={passwordForm.newPassword}
                    onChange={(e) => setPasswordForm(prev => ({ ...prev, newPassword: e.target.value }))}
                    className="w-full px-3 py-2 pr-10 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    required
                    minLength={6}
                  />
                  <button
                    type="button"
                    onClick={() => setShowNewPassword(!showNewPassword)}
                    className="absolute inset-y-0 right-0 pr-3 flex items-center"
                  >
                    {showNewPassword ? (
                      <EyeOff className="w-4 h-4 text-gray-400" />
                    ) : (
                      <Eye className="w-4 h-4 text-gray-400" />
                    )}
                  </button>
                </div>
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  确认新密码
                </label>
                <div className="relative">
                  <input
                    type={showConfirmPassword ? 'text' : 'password'}
                    value={passwordForm.confirmPassword}
                    onChange={(e) => setPasswordForm(prev => ({ ...prev, confirmPassword: e.target.value }))}
                    className="w-full px-3 py-2 pr-10 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    required
                    minLength={6}
                  />
                  <button
                    type="button"
                    onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                    className="absolute inset-y-0 right-0 pr-3 flex items-center"
                  >
                    {showConfirmPassword ? (
                      <EyeOff className="w-4 h-4 text-gray-400" />
                    ) : (
                      <Eye className="w-4 h-4 text-gray-400" />
                    )}
                  </button>
                </div>
              </div>
              
              <div className="flex space-x-3 pt-4">
                <button
                  type="button"
                  onClick={() => {
                    setShowPasswordModal(false);
                    setPasswordForm({
                      currentPassword: '',
                      newPassword: '',
                      confirmPassword: ''
                    });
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
                  {submitting ? '修改中...' : '确认修改'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default Settings;