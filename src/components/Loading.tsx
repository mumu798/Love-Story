import React from 'react';
import { Heart, Loader2 } from 'lucide-react';

interface LoadingProps {
  message?: string;
  type?: 'spinner' | 'hearts' | 'dots';
  size?: 'sm' | 'md' | 'lg';
}

const Loading: React.FC<LoadingProps> = ({ 
  message = '加载中...', 
  type = 'hearts',
  size = 'md'
}) => {
  const sizeClasses = {
    sm: 'w-4 h-4',
    md: 'w-8 h-8',
    lg: 'w-12 h-12'
  };

  const renderLoader = () => {
    switch (type) {
      case 'spinner':
        return (
          <Loader2 className={`${sizeClasses[size]} text-pink-500 animate-spin`} />
        );
      case 'hearts':
        return (
          <div className="flex space-x-1">
            <Heart className={`${sizeClasses[size]} text-pink-400 animate-pulse`} fill="currentColor" />
            <Heart className={`${sizeClasses[size]} text-purple-400 animate-pulse`} fill="currentColor" style={{ animationDelay: '0.2s' }} />
            <Heart className={`${sizeClasses[size]} text-pink-400 animate-pulse`} fill="currentColor" style={{ animationDelay: '0.4s' }} />
          </div>
        );
      case 'dots':
        return (
          <div className="flex space-x-1">
            <div className={`${sizeClasses[size]} bg-pink-400 rounded-full animate-bounce`}></div>
            <div className={`${sizeClasses[size]} bg-purple-400 rounded-full animate-bounce`} style={{ animationDelay: '0.1s' }}></div>
            <div className={`${sizeClasses[size]} bg-pink-400 rounded-full animate-bounce`} style={{ animationDelay: '0.2s' }}></div>
          </div>
        );
      default:
        return null;
    }
  };

  return (
    <div className="flex flex-col items-center justify-center py-8">
      <div className="mb-4">
        {renderLoader()}
      </div>
      {message && (
        <p className="text-gray-600 text-center animate-pulse">{message}</p>
      )}
    </div>
  );
};

export default Loading;