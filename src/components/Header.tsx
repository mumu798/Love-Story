import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Heart, Menu, X, LogOut, User, Settings } from 'lucide-react';

interface HeaderProps {
  user?: {
    username: string;
    displayName: string;
    role: string;
  };
  onLogout?: () => void;
}

const Header: React.FC<HeaderProps> = ({ user, onLogout }) => {
  const [isMenuOpen, setIsMenuOpen] = useState(false);
  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem('token');
    if (onLogout) {
      onLogout();
    }
    navigate('/login');
  };

  const menuItems = [
    { path: '/dashboard', label: '首页', icon: Heart },
    { path: '/anniversaries', label: '纪念日', icon: Heart },
    { path: '/diary', label: '情感日记', icon: Heart },
    { path: '/photos', label: '私密相册', icon: Heart },
    { path: '/todos', label: '待办清单', icon: Heart },
    { path: '/interactions', label: '互动功能', icon: Heart },
    { path: '/settings', label: '系统设置', icon: Settings },
  ];

  return (
    <header className="bg-white/80 backdrop-blur-md border-b border-pink-100 sticky top-0 z-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-center h-16">
          {/* Logo */}
          <div className="flex items-center space-x-2">
            <Heart className="w-8 h-8 text-pink-500" fill="currentColor" />
            <span className="text-xl font-bold gradient-text">情侣小屋</span>
          </div>

          {/* Desktop Navigation */}
          <nav className="hidden md:flex space-x-8">
            {menuItems.map((item) => {
              const Icon = item.icon;
              return (
                <button
                  key={item.path}
                  onClick={() => navigate(item.path)}
                  className="flex items-center space-x-1 text-gray-700 hover:text-pink-600 transition-colors duration-200"
                >
                  <Icon className="w-4 h-4" />
                  <span>{item.label}</span>
                </button>
              );
            })}
          </nav>

          {/* User Menu */}
          <div className="flex items-center space-x-4">
            {user && (
              <div className="hidden md:flex items-center space-x-2 text-gray-700">
                <User className="w-4 h-4" />
                <span>{user.displayName}</span>
                <span className="text-xs text-pink-500">({user.role === 'boyfriend' ? '男朋友' : '女朋友'})</span>
              </div>
            )}
            
            <button
              onClick={handleLogout}
              className="hidden md:flex items-center space-x-1 text-gray-700 hover:text-red-600 transition-colors duration-200"
            >
              <LogOut className="w-4 h-4" />
              <span>退出</span>
            </button>

            {/* Mobile menu button */}
            <button
              onClick={() => setIsMenuOpen(!isMenuOpen)}
              className="md:hidden p-2 rounded-md text-gray-700 hover:text-pink-600 hover:bg-pink-50 transition-colors duration-200"
            >
              {isMenuOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
            </button>
          </div>
        </div>
      </div>

      {/* Mobile Navigation */}
      {isMenuOpen && (
        <div className="md:hidden bg-white/95 backdrop-blur-md border-t border-pink-100">
          <div className="px-4 py-2 space-y-1">
            {user && (
              <div className="flex items-center space-x-2 text-gray-700 py-2 border-b border-pink-100">
                <User className="w-4 h-4" />
                <span>{user.displayName}</span>
                <span className="text-xs text-pink-500">({user.role === 'boyfriend' ? '男朋友' : '女朋友'})</span>
              </div>
            )}
            
            {menuItems.map((item) => {
              const Icon = item.icon;
              return (
                <button
                  key={item.path}
                  onClick={() => {
                    navigate(item.path);
                    setIsMenuOpen(false);
                  }}
                  className="flex items-center space-x-2 w-full text-left py-2 px-3 text-gray-700 hover:text-pink-600 hover:bg-pink-50 rounded-md transition-colors duration-200"
                >
                  <Icon className="w-4 h-4" />
                  <span>{item.label}</span>
                </button>
              );
            })}
            
            <button
              onClick={() => {
                handleLogout();
                setIsMenuOpen(false);
              }}
              className="flex items-center space-x-2 w-full text-left py-2 px-3 text-red-600 hover:bg-red-50 rounded-md transition-colors duration-200"
            >
              <LogOut className="w-4 h-4" />
              <span>退出登录</span>
            </button>
          </div>
        </div>
      )}
    </header>
  );
};

export default Header;