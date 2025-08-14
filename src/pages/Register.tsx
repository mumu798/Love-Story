import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Heart, Lock, User, UserPlus } from 'lucide-react';
import { toast } from 'sonner';

interface RegisterForm {
  username: string;
  password: string;
  confirmPassword: string;
  displayName: string;
  role: 'BOYFRIEND' | 'GIRLFRIEND';
}

const Register: React.FC = () => {
  const [form, setForm] = useState<RegisterForm>({
    username: '',
    password: '',
    confirmPassword: '',
    displayName: '',
    role: 'BOYFRIEND'
  });
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setForm(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    // 表单验证
    if (!form.username || !form.password || !form.confirmPassword || !form.displayName) {
      toast.error('请填写完整的注册信息');
      return;
    }

    if (form.password !== form.confirmPassword) {
      toast.error('两次输入的密码不一致');
      return;
    }

    if (form.password.length < 6) {
      toast.error('密码长度至少6位');
      return;
    }

    setLoading(true);
    
    try {
      const response = await fetch('/api/auth/register', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          username: form.username,
          password: form.password,
          displayName: form.displayName,
          role: form.role
        }),
      });

      const data = await response.json();

      if (data.success) {
        toast.success('注册成功！请登录');
        navigate('/login');
      } else {
        toast.error(data.message || '注册失败');
      }
    } catch (error) {
      console.error('Register error:', error);
      toast.error('网络错误，请稍后重试');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-purple-100 via-pink-50 to-purple-50 py-12 px-4 sm:px-6 lg:px-8">
      <div className="floating-hearts"></div>
      <div className="max-w-md w-full space-y-8">
        <div className="romantic-card p-8">
          <div className="text-center mb-8">
            <div className="heart-decoration mx-auto mb-4"></div>
            <h2 className="text-3xl font-bold gradient-text">
              情侣小屋注册
            </h2>
            <p className="mt-2 text-gray-600">
              创建你们的专属空间 💕
            </p>
          </div>
          
          <form className="space-y-6" onSubmit={handleSubmit}>
            <div className="space-y-4">
              <div>
                <label htmlFor="username" className="block text-sm font-medium text-gray-700 mb-2">
                  用户名
                </label>
                <input
                  id="username"
                  name="username"
                  type="text"
                  required
                  className="romantic-input"
                  placeholder="请输入用户名"
                  value={form.username}
                  onChange={handleInputChange}
                />
              </div>
              
              <div>
                <label htmlFor="password" className="block text-sm font-medium text-gray-700 mb-2">
                  密码
                </label>
                <input
                  id="password"
                  name="password"
                  type="password"
                  required
                  className="romantic-input"
                  placeholder="请输入密码"
                  value={form.password}
                  onChange={handleInputChange}
                />
              </div>
              
              <div>
                <label htmlFor="confirmPassword" className="block text-sm font-medium text-gray-700 mb-2">
                  确认密码
                </label>
                <input
                  id="confirmPassword"
                  name="confirmPassword"
                  type="password"
                  required
                  className="romantic-input"
                  placeholder="请再次输入密码"
                  value={form.confirmPassword}
                  onChange={handleInputChange}
                />
              </div>
              
              <div>
                <label htmlFor="displayName" className="block text-sm font-medium text-gray-700 mb-2">
                  昵称
                </label>
                <input
                  id="displayName"
                  name="displayName"
                  type="text"
                  required
                  className="romantic-input"
                  placeholder="请输入昵称"
                  value={form.displayName}
                  onChange={handleInputChange}
                />
              </div>
              
              <div>
                <label htmlFor="role" className="block text-sm font-medium text-gray-700 mb-2">
                  角色
                </label>
                <select
                  id="role"
                  name="role"
                  required
                  className="romantic-input"
                  value={form.role}
                  onChange={handleInputChange}
                >
                  <option value="BOYFRIEND">男朋友 👨</option>
                  <option value="GIRLFRIEND">女朋友 👩</option>
                </select>
              </div>
            </div>

            <button
              type="submit"
              disabled={loading}
              className="romantic-button w-full"
            >
              {loading ? (
                <div className="flex items-center justify-center">
                  <div className="romantic-loading mr-2"></div>
                  注册中...
                </div>
              ) : (
                '注册 💖'
              )}
            </button>

            <div className="text-center pt-4">
              <button
                type="button"
                onClick={() => navigate('/login')}
                className="text-purple-600 hover:text-purple-700 text-sm font-medium transition-colors duration-200"
              >
                已有账号？点击登录 ✨
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default Register;