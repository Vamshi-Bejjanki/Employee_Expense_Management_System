import React, { useState, useEffect } from 'react';
import {
  Users,
  FileText,
  CheckCircle,
  DollarSign,
  TrendingUp,
  TrendingDown,
  Activity
} from 'lucide-react';

import api from '../shared/services/api';
import Card from '../shared/components/Card';
import Loading from '../shared/components/Loading';

const Dashboard = () => {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadStats();
  }, []);

  const loadStats = async () => {
    try {
      const response = await api.get('/api/admin/stats');
      setStats(response.data);
    } catch (error) {
      console.error('Failed to load stats:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <Loading fullScreen message="Loading dashboard..." />;
  }

  const statCards = [
    {
      title: 'Total Users',
      value: stats?.userStats?.totalUsers || 0,
      icon: Users,
      bgColor: 'bg-blue-50 dark:bg-blue-900/20',
      textColor: 'text-blue-600 dark:text-blue-400',
      change: '+12%',
      trend: 'up'
    },
    {
      title: 'Total Expenses',
      value: stats?.expenseStats?.totalExpenses || 0,
      icon: FileText,
      bgColor: 'bg-purple-50 dark:bg-purple-900/20',
      textColor: 'text-purple-600 dark:text-purple-400',
      change: '+8%',
      trend: 'up'
    },
    {
      title: 'Approved Amount',
      value: `₹${stats?.expenseStats?.totalApprovedAmount || 0}`,
      icon: CheckCircle,
      bgColor: 'bg-green-50 dark:bg-green-900/20',
      textColor: 'text-green-600 dark:text-green-400',
      change: '+15%',
      trend: 'up'
    },
    {
      title: 'Paid Amount',
      value: `₹${stats?.expenseStats?.totalPaidAmount || 0}`,
      icon: DollarSign,
      bgColor: 'bg-yellow-50 dark:bg-yellow-900/20',
      textColor: 'text-yellow-600 dark:text-yellow-400',
      change: '+23%',
      trend: 'up'
    }
  ];

  return (
    <div className="space-y-6">
      {/* Welcome Section */}
      <div className="backdrop-blur-xl bg-gradient-to-r from-blue-500/10 to-purple-500/10 dark:from-blue-500/5 dark:to-purple-500/5 rounded-2xl p-6 border border-blue-200/50 dark:border-blue-700/50">
        <h2 className="text-2xl font-bold text-gray-900 dark:text-white mb-2">
          Welcome to Admin Dashboard
        </h2>
        <p className="text-gray-600 dark:text-gray-400">
          Manage users, monitor expenses, and generate comprehensive reports.
        </p>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {statCards.map((stat, index) => (
          <Card key={index} hover className="p-6">
            <div className="flex items-start justify-between">
              <div className="flex-1">
                <p className="text-sm text-gray-600 dark:text-gray-400">
                  {stat.title}
                </p>
                <h3 className="text-3xl font-bold text-gray-900 dark:text-white">
                  {stat.value}
                </h3>
                <div className="flex items-center gap-1">
                  {stat.trend === 'up' ? (
                    <TrendingUp className="w-4 h-4 text-green-500" />
                  ) : (
                    <TrendingDown className="w-4 h-4 text-red-500" />
                  )}
                  <span className="text-sm text-green-600 dark:text-green-400">
                    {stat.change}
                  </span>
                </div>
              </div>
              <div className={`p-3 rounded-xl ${stat.bgColor}`}>
                <stat.icon className={`w-8 h-8 ${stat.textColor}`} />
              </div>
            </div>
          </Card>
        ))}
      </div>

      {/* Users by Role */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <Card className="p-6">
          <h3 className="text-lg font-bold mb-4">Users by Role</h3>
          <div className="space-y-4">
            {stats?.userStats?.usersByRole &&
              Object.entries(stats.userStats.usersByRole).map(([role, count]) => (
                <div key={role} className="flex justify-between">
                  <span>{role}</span>
                  <span className="font-bold">{count}</span>
                </div>
              ))}
          </div>
        </Card>

        {/* Expense Status */}
        <Card className="p-6">
          <h3 className="text-lg font-bold mb-4">Expense Status Overview</h3>
          <div className="space-y-3">
            <div className="flex justify-between">
              <span>Submitted</span>
              <span>{stats?.expenseStats?.submittedExpenses || 0}</span>
            </div>
            <div className="flex justify-between">
              <span>Approved</span>
              <span>{stats?.expenseStats?.approvedExpenses || 0}</span>
            </div>
            <div className="flex justify-between">
              <span>Rejected</span>
              <span>{stats?.expenseStats?.rejectedExpenses || 0}</span>
            </div>
            <div className="flex justify-between">
              <span>Paid</span>
              <span>{stats?.expenseStats?.paidExpenses || 0}</span>
            </div>
          </div>
        </Card>
      </div>

      {/* Category-wise Expenses */}
      <Card className="p-6">
        <h3 className="text-lg font-bold mb-4">Category-wise Expenses</h3>
        {stats?.categoryWiseExpenses?.length ? (
          stats.categoryWiseExpenses.map((category, index) => (
            <div key={index} className="mb-3">
              <div className="flex justify-between">
                <span>{category.category}</span>
                <span>₹{category.totalAmount}</span>
              </div>
            </div>
          ))
        ) : (
          <p>No expense data available</p>
        )}
      </Card>

      {/* Quick Actions */}
      <Card className="p-6">
        <h3 className="text-lg font-bold mb-4">Quick Actions</h3>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <button className="p-4 bg-blue-500 text-white rounded-xl">
            <Users className="w-6 h-6 mb-2" />
            Add New User
          </button>
          <button className="p-4 bg-purple-500 text-white rounded-xl">
            <FileText className="w-6 h-6 mb-2" />
            View Expenses
          </button>
          <button className="p-4 bg-green-500 text-white rounded-xl">
            <Activity className="w-6 h-6 mb-2" />
            Generate Reports
          </button>
        </div>
      </Card>
    </div>
  );
};

export default Dashboard;
