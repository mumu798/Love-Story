import React from 'react';
import { Heart, Sparkles } from 'lucide-react';

interface EmptyProps {
  message?: string;
  icon?: 'heart' | 'sparkles' | 'default';
  action?: {
    text: string;
    onClick: () => void;
  };
}

const Empty: React.FC<EmptyProps> = ({ 
  message = '暂无数据', 
  icon = 'default',
  action 
}) => {
  const renderIcon = () => {
    switch (icon) {
      case 'heart':
        return <Heart className="w-12 h-12 text-pink-400" />;
      case 'sparkles':
        return <Sparkles className="w-12 h-12 text-purple-400" />;
      default:
        return (
          <svg
            className="w-12 h-12 text-pink-400"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={2}
              d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
            />
          </svg>
        );
    }
  };

  return (
    <div className="flex flex-col items-center justify-center py-12 fade-in-up">
      <div className="w-24 h-24 romantic-card flex items-center justify-center mb-6 pulse-gentle">
        {renderIcon()}
      </div>
      <p className="text-gray-600 text-center mb-4 text-lg">{message}</p>
      {action && (
        <button
          onClick={action.onClick}
          className="romantic-button"
        >
          {action.text}
        </button>
      )}
      <div className="mt-6 flex space-x-2">
        <div className="w-2 h-2 bg-pink-300 rounded-full animate-pulse"></div>
        <div className="w-2 h-2 bg-purple-300 rounded-full animate-pulse" style={{ animationDelay: '0.2s' }}></div>
        <div className="w-2 h-2 bg-pink-300 rounded-full animate-pulse" style={{ animationDelay: '0.4s' }}></div>
      </div>
    </div>
  );
};

export default Empty;