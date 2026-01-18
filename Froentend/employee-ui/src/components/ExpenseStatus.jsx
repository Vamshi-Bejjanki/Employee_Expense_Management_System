import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { 
  LayoutDashboard, 
  Plus, 
  FileText, 
  ArrowLeft,
  Calendar,
  User,
  DollarSign,
  Clock,
  CheckCircle,
  XCircle,
  Download,
  Tag
} from 'lucide-react';
import Navbar from '../shared/components/Navbar';
import Sidebar from '../shared/components/Sidebar';
import Card, { CardBody, CardHeader } from '../shared/components/Card';
import Button from '../shared/components/Button';
import Loading from '../shared/components/Loading';
import api from '../shared/services/api';

const ExpenseStatus = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [expense, setExpense] = useState(null);
  const [loading, setLoading] = useState(true);

  const menuItems = [
    { path: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { path: '/add-expense', label: 'Submit Expense', icon: Plus },
    { path: '/expenses', label: 'My Expenses', icon: FileText },
  ];

  useEffect(() => {
    loadExpense();
  }, [id]);

  const loadExpense = async () => {
    try {
      const response = await api.get(`/employee/expenses/${id}`);
      setExpense(response.data);
    } catch (error) {
      console.error('Error loading expense:', error);
    } finally {
      setLoading(false);
    }
  };

  const downloadProof = async () => {
    try {
      const response = await api.get(`/employee/expenses/${id}/proof`, {
        responseType: 'blob',
      });
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', expense.proofFileName || 'proof.pdf');
      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (error) {
      console.error('Error downloading proof:', error);
    }
  };

  const getStatusColor = (status) => {
    const colors = {
      SUBMITTED: 'text-yellow-600 dark:text-yellow-400 bg-yellow-50 dark:bg-yellow-900/20',
      APPROVED: 'text-green-600 dark:text-green-400 bg-green-50 dark:bg-green-900/20',
      REJECTED: 'text-red-600 dark:text-red-400 bg-red-50 dark:bg-red-900/20',
      PAID: 'text-blue-600 dark:text-blue-400 bg-blue-50 dark:bg-blue-900/20',
    };
    return colors[status] || '';
  };

  const getStatusIcon = (status) => {
    const icons = {
      SUBMITTED: Clock,
      APPROVED: CheckCircle,
      REJECTED: XCircle,
      PAID: DollarSign,
    };
    const Icon = icons[status] || Clock;
    return <Icon className="w-6 h-6" />;
  };

  if (loading) {
    return <Loading fullScreen message="Loading expense details..." />;
  }

  if (!expense) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <p className="text-gray-600 dark:text-gray-400 mb-4">Expense not found</p>
          <Button onClick={() => navigate('/expenses')}>Back to Expenses</Button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen">
      <Navbar title="Expense Details" />
      <Sidebar menuItems={menuItems} />
      
      <main className="lg:ml-64 p-6 mt-16">
        <div className="max-w-4xl mx-auto">
          <Button
            variant="ghost"
            icon={<ArrowLeft className="w-5 h-5" />}
            onClick={() => navigate('/expenses')}
            className="mb-6"
          >
            Back to Expenses
          </Button>

          {/* Status Header */}
          <Card className="mb-6">
            <CardBody>
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-4">
                  <div className={`p-3 rounded-full ${getStatusColor(expense.status)}`}>
                    {getStatusIcon(expense.status)}
                  </div>
                  <div>
                    <h2 className="text-2xl font-bold text-gray-900 dark:text-white">
                      ₹{expense.amount}
                    </h2>
                    <p className="text-gray-600 dark:text-gray-400 mt-1">
                      Status: <span className="font-semibold">{expense.status}</span>
                    </p>
                  </div>
                </div>
                <Button
                  variant="outline"
                  icon={<Download className="w-5 h-5" />}
                  onClick={downloadProof}
                >
                  Download Proof
                </Button>
              </div>
            </CardBody>
          </Card>

          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {/* Expense Details */}
            <Card>
              <CardHeader>
                <h3 className="text-lg font-bold text-gray-900 dark:text-white">
                  Expense Information
                </h3>
              </CardHeader>
              <CardBody>
                <div className="space-y-4">
                  <div className="flex items-start gap-3">
                    <Tag className="w-5 h-5 text-gray-400 mt-0.5" />
                    <div>
                      <p className="text-sm text-gray-500 dark:text-gray-400">Category</p>
                      <p className="font-medium text-gray-900 dark:text-white">{expense.category}</p>
                    </div>
                  </div>

                  <div className="flex items-start gap-3">
                    <Calendar className="w-5 h-5 text-gray-400 mt-0.5" />
                    <div>
                      <p className="text-sm text-gray-500 dark:text-gray-400">Expense Date</p>
                      <p className="font-medium text-gray-900 dark:text-white">
                        {new Date(expense.expenseDate).toLocaleDateString()}
                      </p>
                    </div>
                  </div>

                  <div className="flex items-start gap-3">
                    <FileText className="w-5 h-5 text-gray-400 mt-0.5" />
                    <div>
                      <p className="text-sm text-gray-500 dark:text-gray-400">Description</p>
                      <p className="font-medium text-gray-900 dark:text-white">{expense.description}</p>
                    </div>
                  </div>

                  <div className="flex items-start gap-3">
                    <Clock className="w-5 h-5 text-gray-400 mt-0.5" />
                    <div>
                      <p className="text-sm text-gray-500 dark:text-gray-400">Submitted On</p>
                      <p className="font-medium text-gray-900 dark:text-white">
                        {new Date(expense.submittedAt).toLocaleString()}
                      </p>
                    </div>
                  </div>
                </div>
              </CardBody>
            </Card>

            {/* Manager & Approval Info */}
            <Card>
              <CardHeader>
                <h3 className="text-lg font-bold text-gray-900 dark:text-white">
                  Review Information
                </h3>
              </CardHeader>
              <CardBody>
                <div className="space-y-4">
                  <div className="flex items-start gap-3">
                    <User className="w-5 h-5 text-gray-400 mt-0.5" />
                    <div>
                      <p className="text-sm text-gray-500 dark:text-gray-400">Assigned Manager</p>
                      <p className="font-medium text-gray-900 dark:text-white">
                        {expense.manager.fullName}
                      </p>
                      <p className="text-xs text-gray-500 dark:text-gray-500">
                        {expense.manager.email}
                      </p>
                    </div>
                  </div>

                  {expense.approvalInfo && (
                    <>
                      <div className="flex items-start gap-3">
                        {expense.approvalInfo.status === 'APPROVED' ? (
                          <CheckCircle className="w-5 h-5 text-green-500 mt-0.5" />
                        ) : (
                          <XCircle className="w-5 h-5 text-red-500 mt-0.5" />
                        )}
                        <div>
                          <p className="text-sm text-gray-500 dark:text-gray-400">Approval Status</p>
                          <p className="font-medium text-gray-900 dark:text-white">
                            {expense.approvalInfo.status}
                          </p>
                        </div>
                      </div>

                      {expense.approvalInfo.rejectionReason && (
                        <div className="p-4 rounded-lg bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800">
                          <p className="text-sm font-medium text-red-800 dark:text-red-200 mb-1">
                            Rejection Reason:
                          </p>
                          <p className="text-sm text-red-700 dark:text-red-300">
                            {expense.approvalInfo.rejectionReason}
                          </p>
                        </div>
                      )}

                      <div className="flex items-start gap-3">
                        <Clock className="w-5 h-5 text-gray-400 mt-0.5" />
                        <div>
                          <p className="text-sm text-gray-500 dark:text-gray-400">Reviewed On</p>
                          <p className="font-medium text-gray-900 dark:text-white">
                            {new Date(expense.approvalInfo.reviewedAt).toLocaleString()}
                          </p>
                        </div>
                      </div>
                    </>
                  )}

                  {expense.paymentInfo && (
                    <>
                      <div className="flex items-start gap-3">
                        <DollarSign className="w-5 h-5 text-blue-500 mt-0.5" />
                        <div>
                          <p className="text-sm text-gray-500 dark:text-gray-400">Payment Status</p>
                          <p className="font-medium text-gray-900 dark:text-white">
                            {expense.paymentInfo.paymentStatus}
                          </p>
                        </div>
                      </div>

                      <div className="flex items-start gap-3">
                        <CheckCircle className="w-5 h-5 text-blue-500 mt-0.5" />
                        <div>
                          <p className="text-sm text-gray-500 dark:text-gray-400">Paid Amount</p>
                          <p className="font-medium text-gray-900 dark:text-white">
                            ₹{expense.paymentInfo.paidAmount}
                          </p>
                        </div>
                      </div>

                      <div className="flex items-start gap-3">
                        <Clock className="w-5 h-5 text-gray-400 mt-0.5" />
                        <div>
                          <p className="text-sm text-gray-500 dark:text-gray-400">Paid On</p>
                          <p className="font-medium text-gray-900 dark:text-white">
                            {new Date(expense.paymentInfo.paidAt).toLocaleString()}
                          </p>
                        </div>
                      </div>
                    </>
                  )}
                </div>
              </CardBody>
            </Card>
          </div>
        </div>
      </main>
    </div>
  );
};

export default ExpenseStatus;