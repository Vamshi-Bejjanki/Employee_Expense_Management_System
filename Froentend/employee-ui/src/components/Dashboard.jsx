import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { 
  LayoutDashboard, 
  Plus, 
  FileText, 
  Clock, 
  CheckCircle, 
  XCircle, 
  DollarSign,
  TrendingUp,
  Eye
} from 'lucide-react';
import Navbar from '../shared/components/Navbar';
import Sidebar from '../shared/components/Sidebar';
import Card, { CardBody, CardHeader } from '../shared/components/Card';
import Button from '../shared/components/Button';
import Loading from '../shared/components/Loading';
import api from '../shared/services/api';

const Dashboard = () => {
  const navigate = useNavigate();
  const [expenses, setExpenses] = useState([]);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  const menuItems = [
    { path: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { path: '/add-expense', label: 'Submit Expense', icon: Plus },
    { path: '/expenses', label: 'My Expenses', icon: FileText },
  ];

  useEffect(() => {
    loadDashboardData();
  }, []);

  const loadDashboardData = async () => {
    try {
      const response = await api.get('/employee/expenses');
      const expensesData = response.data;
      setExpenses(expensesData);

      // Calculate stats
      const totalExpenses = expensesData.length;
      const submitted = expensesData.filter(e => e.status === 'SUBMITTED').length;
      const approved = expensesData.filter(e => e.status === 'APPROVED').length;
      const rejected = expensesData.filter(e => e.status === 'REJECTED').length;
      const paid = expensesData.filter(e => e.status === 'PAID').length;
      
      const totalAmount = expensesData.reduce((sum, e) => sum + e.amount, 0);
      const paidAmount = expensesData
        .filter(e => e.status === 'PAID')
        .reduce((sum, e) => sum + e.amount, 0);

      setStats({
        total: totalExpenses,
        submitted,
        approved,
        rejected,
        paid,
        totalAmount,
        paidAmount,
      });
    } catch (error) {
      console.error('Error loading dashboard:', error);
    } finally {
      setLoading(false);
    }
  };

  const getStatusBadge = (status) => {
    const badges = {
      SUBMITTED: 'badge badge-warning',
      APPROVED: 'badge badge-success',
      REJECTED: 'badge badge-danger',
      PAID: 'badge badge-primary',
    };
    return badges[status] || 'badge';
  };

  if (loading) {
    return <Loading fullScreen message="Loading dashboard..." />;
  }

  return (
    <div className="min-h-screen">
      <Navbar title="Employee Dashboard" />
      <Sidebar menuItems={menuItems} />
      
      <main className="lg:ml-64 p-6 mt-16">
        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <Card hover gradient>
            <CardBody>
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-600 dark:text-gray-400">Total Expenses</p>
                  <p className="text-3xl font-bold text-gray-900 dark:text-white mt-1">
                    {stats?.total || 0}
                  </p>
                </div>
                <div className="w-12 h-12 rounded-full bg-blue-100 dark:bg-blue-900/30 flex items-center justify-center">
                  <FileText className="w-6 h-6 text-blue-600 dark:text-blue-400" />
                </div>
              </div>
            </CardBody>
          </Card>

          <Card hover gradient>
            <CardBody>
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-600 dark:text-gray-400">Pending</p>
                  <p className="text-3xl font-bold text-gray-900 dark:text-white mt-1">
                    {stats?.submitted || 0}
                  </p>
                </div>
                <div className="w-12 h-12 rounded-full bg-yellow-100 dark:bg-yellow-900/30 flex items-center justify-center">
                  <Clock className="w-6 h-6 text-yellow-600 dark:text-yellow-400" />
                </div>
              </div>
            </CardBody>
          </Card>

          <Card hover gradient>
            <CardBody>
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-600 dark:text-gray-400">Approved</p>
                  <p className="text-3xl font-bold text-gray-900 dark:text-white mt-1">
                    {stats?.approved || 0}
                  </p>
                </div>
                <div className="w-12 h-12 rounded-full bg-green-100 dark:bg-green-900/30 flex items-center justify-center">
                  <CheckCircle className="w-6 h-6 text-green-600 dark:text-green-400" />
                </div>
              </div>
            </CardBody>
          </Card>

          <Card hover gradient>
            <CardBody>
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-600 dark:text-gray-400">Total Amount</p>
                  <p className="text-3xl font-bold text-gray-900 dark:text-white mt-1">
                    ₹{stats?.totalAmount?.toFixed(2) || '0.00'}
                  </p>
                </div>
                <div className="w-12 h-12 rounded-full bg-purple-100 dark:bg-purple-900/30 flex items-center justify-center">
                  <DollarSign className="w-6 h-6 text-purple-600 dark:text-purple-400" />
                </div>
              </div>
            </CardBody>
          </Card>
        </div>

        {/* Quick Actions */}
        <Card className="mb-8">
          <CardHeader>
            <h2 className="text-xl font-bold text-gray-900 dark:text-white">
              Quick Actions
            </h2>
          </CardHeader>
          <CardBody>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <Button
                variant="primary"
                size="lg"
                icon={<Plus className="w-5 h-5" />}
                onClick={() => navigate('/add-expense')}
                className="w-full"
              >
                Submit New Expense
              </Button>
              <Button
                variant="outline"
                size="lg"
                icon={<FileText className="w-5 h-5" />}
                onClick={() => navigate('/expenses')}
                className="w-full"
              >
                View All Expenses
              </Button>
              <Button
                variant="ghost"
                size="lg"
                icon={<TrendingUp className="w-5 h-5" />}
                onClick={() => {}}
                className="w-full"
              >
                Expense Analytics
              </Button>
            </div>
          </CardBody>
        </Card>

        {/* Recent Expenses */}
        <Card>
          <CardHeader>
            <div className="flex justify-between items-center">
              <h2 className="text-xl font-bold text-gray-900 dark:text-white">
                Recent Expenses
              </h2>
              <Button
                variant="ghost"
                size="sm"
                onClick={() => navigate('/expenses')}
              >
                View All
              </Button>
            </div>
          </CardHeader>
          <CardBody>
            {expenses.length === 0 ? (
              <div className="text-center py-12">
                <FileText className="w-16 h-16 text-gray-300 dark:text-gray-600 mx-auto mb-4" />
                <p className="text-gray-600 dark:text-gray-400 mb-4">
                  No expenses submitted yet
                </p>
                <Button
                  variant="primary"
                  icon={<Plus className="w-5 h-5" />}
                  onClick={() => navigate('/add-expense')}
                >
                  Submit Your First Expense
                </Button>
              </div>
            ) : (
              <div className="space-y-4">
                {expenses.slice(0, 5).map((expense) => (
                  <div
                    key={expense.id}
                    className="flex items-center justify-between p-4 rounded-lg bg-gray-50 dark:bg-gray-800/50 hover:shadow-md transition-all cursor-pointer"
                    onClick={() => navigate(`/expense-status/${expense.id}`)}
                  >
                    <div className="flex-1">
                      <div className="flex items-center gap-3 mb-1">
                        <h3 className="font-semibold text-gray-900 dark:text-white">
                          ₹{expense.amount}
                        </h3>
                        <span className={getStatusBadge(expense.status)}>
                          {expense.status}
                        </span>
                      </div>
                      <p className="text-sm text-gray-600 dark:text-gray-400">
                        {expense.category} • {expense.description}
                      </p>
                      <p className="text-xs text-gray-500 dark:text-gray-500 mt-1">
                        {new Date(expense.submittedAt).toLocaleDateString()}
                      </p>
                    </div>
                    <Button
                      variant="ghost"
                      size="sm"
                      icon={<Eye className="w-4 h-4" />}
                    >
                      View
                    </Button>
                  </div>
                ))}
              </div>
            )}
          </CardBody>
        </Card>
      </main>
    </div>
  );
};

export default Dashboard;