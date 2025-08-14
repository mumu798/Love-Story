import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Heart, Lock, User } from 'lucide-react';
import { toast } from 'sonner';

interface LoginForm {
  username: string;
  password: string;
}

const Login: React.FC = () => {
  const [form, setForm] = useState<LoginForm>({
    username: '',
    password: ''
  });
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setForm(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!form.username || !form.password) {
      toast.error('请填写完整的登录信息');
      return;
    }

    setLoading(true);
    
    try {
      const response = await fetch('/api/auth/login', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(form),
      });

      const data = await response.json();

      if (data.success) {
        // 保存JWT token
        localStorage.setItem('token', data.token);
        localStorage.setItem('user', JSON.stringify(data.user));
        
        toast.success('登录成功！');
        navigate('/dashboard');
      } else {
        toast.error(data.message || '登录失败');
      }
    } catch (error) {
      console.error('Login error:', error);
      toast.error('网络错误，请稍后重试');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-pink-100 via-purple-50 to-pink-50 py-12 px-4 sm:px-6 lg:px-8">
      <div className="floating-hearts"></div>
      <div className="max-w-md w-full space-y-8">
        <div className="romantic-card p-8">
          <div className="text-center mb-8">
            <div className="heart-decoration mx-auto mb-4"></div>
            <h2 className="text-3xl font-bold gradient-text">
              情侣小屋登录
            </h2>
            <p className="mt-2 text-gray-600">
              欢迎回到你们的专属空间 💕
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
            </div>

            <button
              type="submit"
              disabled={loading}
              className="romantic-button w-full"
            >
              {loading ? (
                <div className="flex items-center justify-center">
                  <div className="romantic-loading mr-2"></div>
                  登录中...
                </div>
              ) : (
                '登录 💖'
              )}
            </button>

            <div className="text-center pt-4">
              <button
                type="button"
                onClick={() => navigate('/register')}
                className="text-pink-600 hover:text-pink-700 text-sm font-medium transition-colors duration-200"
              >
                还没有账号？点击注册 ✨
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default Login;