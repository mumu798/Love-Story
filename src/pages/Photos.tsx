import React, { useState, useEffect } from 'react';
import { Camera, Upload, Plus, Edit, Trash2, Download, Search, Filter, ArrowLeft, Image as ImageIcon, Eye, X } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'sonner';
import Header from '../components/Header';
import Loading from '../components/Loading';
import Empty from '../components/Empty';

interface Photo {
  id: number;
  filename: string;
  originalName: string;
  filePath: string;
  fileSize: number;
  mimeType: string;
  category: string;
  description?: string;
  uploaderId: number;
  uploaderName: string;
  createdAt: string;
  fileUrl: string;
}

interface UploadForm {
  category: string;
  description: string;
}

const categoryOptions = [
  { value: 'daily', label: '日常生活', color: 'bg-blue-100 text-blue-600' },
  { value: 'travel', label: '旅行回忆', color: 'bg-green-100 text-green-600' },
  { value: 'special', label: '特殊时刻', color: 'bg-purple-100 text-purple-600' },
  { value: 'anniversary', label: '纪念日', color: 'bg-red-100 text-red-600' },
  { value: 'selfie', label: '自拍合照', color: 'bg-pink-100 text-pink-600' },
  { value: 'food', label: '美食记录', color: 'bg-yellow-100 text-yellow-600' },
  { value: 'other', label: '其他', color: 'bg-gray-100 text-gray-600' }
];

const Photos: React.FC = () => {
  const [photos, setPhotos] = useState<Photo[]>([]);
  const [loading, setLoading] = useState(true);
  const [uploading, setUploading] = useState(false);
  const [showUploadModal, setShowUploadModal] = useState(false);
  const [selectedFiles, setSelectedFiles] = useState<FileList | null>(null);
  const [uploadForm, setUploadForm] = useState<UploadForm>({
    category: 'daily',
    description: ''
  });
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedCategory, setSelectedCategory] = useState<string>('');
  const [selectedPhoto, setSelectedPhoto] = useState<Photo | null>(null);
  const [currentUser, setCurrentUser] = useState<any>(null);
  const navigate = useNavigate();

  useEffect(() => {
    loadCurrentUser();
    loadPhotos();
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

  const loadPhotos = async () => {
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        navigate('/login');
        return;
      }

      const response = await fetch('/api/photos', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      const data = await response.json();
      if (data.success) {
        setPhotos(data.data);
      } else {
        toast.error('加载照片失败');
      }
    } catch (error) {
      console.error('Failed to load photos:', error);
      toast.error('网络错误');
    } finally {
      setLoading(false);
    }
  };

  const handleFileSelect = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = e.target.files;
    if (files && files.length > 0) {
      // 验证文件类型
      const validTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];
      const invalidFiles = Array.from(files).filter(file => !validTypes.includes(file.type));
      
      if (invalidFiles.length > 0) {
        toast.error('只支持 JPG、PNG、GIF、WebP 格式的图片');
        return;
      }
      
      // 验证文件大小（10MB限制）
      const maxSize = 10 * 1024 * 1024;
      const oversizedFiles = Array.from(files).filter(file => file.size > maxSize);
      
      if (oversizedFiles.length > 0) {
        toast.error('单个文件大小不能超过 10MB');
        return;
      }
      
      setSelectedFiles(files);
      setShowUploadModal(true);
    }
  };

  const handleUpload = async () => {
    if (!selectedFiles || selectedFiles.length === 0) {
      toast.error('请选择要上传的文件');
      return;
    }

    setUploading(true);
    
    try {
      const token = localStorage.getItem('token');
      const formData = new FormData();
      
      // 添加文件
      Array.from(selectedFiles).forEach(file => {
        formData.append('files', file);
      });
      
      // 添加其他信息
      formData.append('category', uploadForm.category);
      formData.append('description', uploadForm.description);
      
      const response = await fetch('/api/photos/batch-upload', {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`
        },
        body: formData
      });

      const data = await response.json();
      if (data.success) {
        toast.success(`成功上传 ${data.data.successCount} 张照片`);
        if (data.data.failureCount > 0) {
          toast.warning(`${data.data.failureCount} 张照片上传失败`);
        }
        setShowUploadModal(false);
        setSelectedFiles(null);
        resetUploadForm();
        loadPhotos();
      } else {
        toast.error(data.message || '上传失败');
      }
    } catch (error) {
      console.error('Failed to upload photos:', error);
      toast.error('网络错误');
    } finally {
      setUploading(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('确定要删除这张照片吗？')) {
      return;
    }

    try {
      const token = localStorage.getItem('token');
      const response = await fetch(`/api/photos/${id}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });

      const data = await response.json();
      if (data.success) {
        toast.success('照片删除成功');
        loadPhotos();
        setSelectedPhoto(null);
      } else {
        toast.error(data.message || '删除失败');
      }
    } catch (error) {
      console.error('Failed to delete photo:', error);
      toast.error('网络错误');
    }
  };

  const handleDownload = async (photo: Photo) => {
    try {
      const token = localStorage.getItem('token');
      const response = await fetch(photo.fileUrl, {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      
      if (response.ok) {
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = photo.originalName;
        document.body.appendChild(a);
        a.click();
        window.URL.revokeObjectURL(url);
        document.body.removeChild(a);
        toast.success('下载成功');
      } else {
        toast.error('下载失败');
      }
    } catch (error) {
      console.error('Failed to download photo:', error);
      toast.error('下载失败');
    }
  };

  const resetUploadForm = () => {
    setUploadForm({
      category: 'daily',
      description: ''
    });
  };

  const handleUploadFormChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setUploadForm(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const filteredPhotos = photos.filter(photo => {
    const matchesSearch = photo.originalName.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         (photo.description && photo.description.toLowerCase().includes(searchTerm.toLowerCase()));
    const matchesCategory = !selectedCategory || photo.category === selectedCategory;
    return matchesSearch && matchesCategory;
  });

  const getCategoryInfo = (category: string) => {
    return categoryOptions.find(option => option.value === category) || categoryOptions[categoryOptions.length - 1];
  };

  const formatFileSize = (bytes: number) => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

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
          <Loading type="hearts" message="加载私密相册中..." />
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
          <h1 className="gradient-text text-3xl font-bold mb-2">私密相册</h1>
          <p className="text-gray-600">珍藏你们的美好回忆 📸</p>
        </div>

        {/* 搜索和筛选栏 */}
        <div className="flex flex-col lg:flex-row justify-between items-start lg:items-center mb-8 space-y-4 lg:space-y-0">
          <div className="flex flex-col sm:flex-row space-y-3 sm:space-y-0 sm:space-x-4 flex-1">
            {/* 搜索框 */}
            <div className="relative flex-1 max-w-md">
              <Search className="absolute left-4 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5" />
              <input
                type="text"
                placeholder="搜索照片描述..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                className="romantic-input pl-12"
              />
            </div>
            
            {/* 分类筛选 */}
            <select
              value={selectedCategory}
              onChange={(e) => setSelectedCategory(e.target.value)}
              className="romantic-input min-w-[140px]"
            >
              <option value="">全部分类</option>
              {categoryOptions.map(category => (
                <option key={category.value} value={category.value}>
                  {category.label}
                </option>
              ))}
            </select>
          </div>

          {/* 上传按钮 */}
          <div className="flex space-x-2">
            <input
              type="file"
              id="photo-upload"
              multiple
              accept="image/*"
              onChange={handleFileSelect}
              className="hidden"
            />
            <label
              htmlFor="photo-upload"
              className="romantic-button flex items-center cursor-pointer"
            >
              <Upload className="w-5 h-5 mr-2" />
              上传照片
            </label>
          </div>
        </div>

        {/* 照片网格 */}
        <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 xl:grid-cols-6 gap-4">
          {filteredPhotos.map((photo) => {
            const categoryInfo = getCategoryInfo(photo.category);
            const isOwner = currentUser && currentUser.id === photo.uploaderId;
            
            return (
              <div
                key={photo.id}
                className="group relative bg-white/80 backdrop-blur-sm rounded-xl overflow-hidden shadow-lg hover:shadow-xl transition-all duration-200 cursor-pointer"
                onClick={() => setSelectedPhoto(photo)}
              >
                <div className="aspect-square relative overflow-hidden">
                  <img
                    src={photo.fileUrl}
                    alt={photo.originalName}
                    className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-200"
                    loading="lazy"
                  />
                  <div className="absolute inset-0 bg-black/0 group-hover:bg-black/20 transition-colors duration-200" />
                  
                  {/* 分类标签 */}
                  <div className={`absolute top-2 left-2 px-2 py-1 rounded-full text-xs font-medium ${categoryInfo.color}`}>
                    {categoryInfo.label}
                  </div>
                  
                  {/* 操作按钮 */}
                  {isOwner && (
                    <div className="absolute top-2 right-2 opacity-0 group-hover:opacity-100 transition-opacity duration-200">
                      <button
                        onClick={(e) => {
                          e.stopPropagation();
                          handleDelete(photo.id);
                        }}
                        className="p-1 bg-red-500 text-white rounded-full hover:bg-red-600 transition-colors duration-200"
                      >
                        <Trash2 className="w-3 h-3" />
                      </button>
                    </div>
                  )}
                </div>
                
                <div className="p-3">
                  <p className="text-sm font-medium text-gray-800 truncate">{photo.originalName}</p>
                  <p className="text-xs text-gray-500">{formatDate(photo.createdAt)}</p>
                  <p className="text-xs text-gray-400">{formatFileSize(photo.fileSize)}</p>
                </div>
              </div>
            );
          })}
        </div>

        {filteredPhotos.length === 0 && (
          <Empty 
            icon="heart"
            message={searchTerm || selectedCategory ? '没有找到匹配的照片' : '还没有任何照片'}
            action={{
              text: "上传第一张照片",
              onClick: () => setShowUploadModal(true)
            }}
          />
        )}
      </div>

      {/* 上传模态框 */}
      {showUploadModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-2xl p-6 w-full max-w-md max-h-[90vh] overflow-y-auto">
            <h3 className="text-xl font-semibold text-gray-800 mb-4">
              上传照片 ({selectedFiles?.length || 0} 张)
            </h3>
            
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  分类
                </label>
                <select
                  name="category"
                  value={uploadForm.category}
                  onChange={handleUploadFormChange}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-pink-500 focus:border-transparent"
                >
                  {categoryOptions.map(category => (
                    <option key={category.value} value={category.value}>
                      {category.label}
                    </option>
                  ))}
                </select>
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  描述（可选）
                </label>
                <textarea
                  name="description"
                  value={uploadForm.description}
                  onChange={handleUploadFormChange}
                  rows={3}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-pink-500 focus:border-transparent"
                  placeholder="为这些照片添加描述..."
                />
              </div>
              
              {/* 文件预览 */}
              {selectedFiles && (
                <div className="max-h-40 overflow-y-auto">
                  <p className="text-sm font-medium text-gray-700 mb-2">选中的文件：</p>
                  <div className="space-y-1">
                    {Array.from(selectedFiles).map((file, index) => (
                      <div key={index} className="flex items-center justify-between text-sm text-gray-600 bg-gray-50 p-2 rounded">
                        <span className="truncate">{file.name}</span>
                        <span className="text-xs text-gray-400">{formatFileSize(file.size)}</span>
                      </div>
                    ))}
                  </div>
                </div>
              )}
              
              <div className="flex space-x-3 pt-4">
                <button
                  type="button"
                  onClick={() => {
                    setShowUploadModal(false);
                    setSelectedFiles(null);
                    resetUploadForm();
                  }}
                  className="flex-1 px-4 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 transition-colors duration-200"
                  disabled={uploading}
                >
                  取消
                </button>
                <button
                  onClick={handleUpload}
                  disabled={uploading}
                  className="flex-1 px-4 py-2 bg-gradient-to-r from-pink-500 to-purple-500 text-white rounded-lg hover:from-pink-600 hover:to-purple-600 transition-all duration-200 disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {uploading ? '上传中...' : '开始上传'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* 照片详情模态框 */}
      {selectedPhoto && (
        <div className="fixed inset-0 bg-black/80 flex items-center justify-center p-4 z-50" onClick={() => setSelectedPhoto(null)}>
          <div className="bg-white rounded-2xl p-6 max-w-4xl max-h-[90vh] overflow-y-auto" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-start justify-between mb-4">
              <div>
                <h3 className="text-xl font-semibold text-gray-800">{selectedPhoto.originalName}</h3>
                <p className="text-sm text-gray-500">由 {selectedPhoto.uploaderName} 上传于 {formatDate(selectedPhoto.createdAt)}</p>
              </div>
              <div className="flex space-x-2">
                <button
                  onClick={() => handleDownload(selectedPhoto)}
                  className="p-2 text-gray-600 hover:text-blue-600 transition-colors duration-200"
                >
                  <Download className="w-5 h-5" />
                </button>
                <button
                  onClick={() => setSelectedPhoto(null)}
                  className="p-2 text-gray-600 hover:text-gray-800 transition-colors duration-200"
                >
                  ✕
                </button>
              </div>
            </div>
            
            <div className="mb-4">
              <img
                src={selectedPhoto.fileUrl}
                alt={selectedPhoto.originalName}
                className="w-full max-h-96 object-contain rounded-lg"
              />
            </div>
            
            <div className="grid grid-cols-2 gap-4 text-sm">
              <div>
                <span className="font-medium text-gray-700">分类：</span>
                <span className={`ml-2 px-2 py-1 rounded-full text-xs ${getCategoryInfo(selectedPhoto.category).color}`}>
                  {getCategoryInfo(selectedPhoto.category).label}
                </span>
              </div>
              <div>
                <span className="font-medium text-gray-700">文件大小：</span>
                <span className="text-gray-600 ml-2">{formatFileSize(selectedPhoto.fileSize)}</span>
              </div>
              <div>
                <span className="font-medium text-gray-700">文件类型：</span>
                <span className="text-gray-600 ml-2">{selectedPhoto.mimeType}</span>
              </div>
            </div>
            
            {selectedPhoto.description && (
              <div className="mt-4">
                <span className="font-medium text-gray-700">描述：</span>
                <p className="text-gray-600 mt-1">{selectedPhoto.description}</p>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default Photos;