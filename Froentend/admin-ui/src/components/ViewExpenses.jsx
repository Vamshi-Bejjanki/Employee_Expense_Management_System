import React, { useState, useEffect } from 'react';
import { Search, Filter, Download, Eye, Calendar } from 'lucide-react';
import api from '../../../shared/services/api';
import Card from '../../../shared/components/Card';
import Button from '../../../shared/components/Button';
import Loading from '../../../shared/components/Loading';

const ViewExpenses = () => {
  const [expenses, setExpenses] = useState([]);
  const [filteredExpenses, setFilteredExpenses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [categoryFilter, setCategoryFilter] = useState('ALL');
  const [selectedExpense, setSelectedExpense] = useState(null);

  useEffect(() => {
    loadExpenses();
  }, []);

  useEffect(() => {
    filterExpenses();
  }, [expenses, searchTerm, statusFilter, categoryFilter]);

  const loadExpenses = async () => {
    try {
      const response = await api.post('/reports/expenses/filter', {});
      setExpenses(response.data);
    } catch (error) {
      console.error('Failed to load expenses:', error);
    } finally {
      setLoading(false);
    }
  };

  const filterExpenses = () => {
    let filtered = expenses;

    if (searchTerm) {
      filtered = filtered.filter(expense =>
        expense.employeeName.toLowerCase().includes(searchTerm.toLowerCase()) ||
        expense.employeeId.toLowerCase().includes(searchTerm.toLowerCase()) ||
        expense.description.toLowerCase().includes(searchTerm.toLowerCase())
      );
    }

    if (statusFilter !== 'ALL') {
      filtered = filtered.filter(expense => expense.status === statusFilter);
    }

    if (categoryFilter !== 'ALL') {
      filtered = filtered.filter(expense => expense.category === categoryFilter);
    }

    setFilteredExpenses(filtered);
  };

  const getStatusColor = (status) => {
    const colors = {
      SUBMITTED: 'badge-warning',
      APPROVED: 'badge-success',
      REJECTED: 'badge-danger',
      PAID: 'badge-primary'
    };
    return colors[status] || 'badge';
  };

  const handleExport = async () => {
    try {
      const response = await api.post('/reports/export/expenses/filter', {
        status: statusFilter !== 'ALL' ? statusFilter : null,
        category: categoryFilter !== 'ALL' ? categoryFilter : null
      }, {
        responseType: 'blob'
      });

      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', 'expenses_report.xlsx');
      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (error) {
      alert('Failed to export expenses');
    }
  };

  if (loading) {
    return <Loading fullScreen message="Loading expenses..." />;
  }

  const categories = [...new Set(expenses.map(e => e.category))];

  return (
    <div className="space-y-6">
      {/* Header */}
      <Card className="p-6">
        <div className="flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
          <div>
            <h2 className="text-2xl font-bold text-gray-900 dark:text-white">
              All Expenses
            </h2>
            <p className="text-gray-600 dark:text-gray-400 mt-1">
              {filteredExpenses.length} of {expenses.length} expenses
            </p>
          </div>
          <Button
            variant="success"
            icon={<Download className="w-5 h-5" />}
            onClick={handleExport}
          >
            Export to Excel
          </Button>
        </div>
      </Card>

      {/* Filters */}
      <Card className="p-6">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
            <input
              type="text"
              placeholder="Search expenses..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="w-full pl-10 pr-4 py-2.5 input-glass"
            />
          </div>

          <div className="relative">
            <Filter className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
            <select
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
              className="w-full pl-10 pr-4 py-2.5 input-glass"
            >
              <option value="ALL">All Status</option>
              <option value="SUBMITTED">Submitted</option>
              <option value="APPROVED">Approved</option>
              <option value="REJECTED">Rejected</option>
              <option value="PAID">Paid</option>
            </select>
          </div>

          <div className="relative">
            <Filter className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
            <select
              value={categoryFilter}
              onChange={(e) => setCategoryFilter(e.target.value)}
              className="w-full pl-10 pr-4 py-2.5 input-glass"
            >
              <option value="ALL">All Categories</option>
              {categories.map(cat => (
                <option key={cat} value={cat}>{cat}</option>
              ))}
            </select>
          </div>
        </div>
      </Card>

      {/* Expenses List */}
      <div className="grid grid-cols-1 gap-4">
        {filteredExpenses.map((expense) => (
          <Card key={expense.id} hover className="p-6">
            <div className="flex items-start justify-between">
              <div className="flex-1">
                <div className="flex items-center gap-3 mb-2">
                  <h3 className="text-lg font-bold text-gray-900 dark:text-white">
                    ₹{expense.amount}
                  </h3>
                  <span className="badge badge-info">{expense.category}</span>
                  <span className={`badge ${getStatusColor(expense.status)}`}>
                    {expense.status}
                  </span>
                </div>

                <p className="text-gray-600 dark:text-gray-400 mb-3">
                  {expense.description}
                </p>

                <div className="grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
                  <div>
                    <p className="text-gray-500 dark:text-gray-400">Employee</p>
                    <p className="font-medium text-gray-900 dark:text-white">
                      {expense.employeeName}
                    </p>
                  </div>
                  <div>
                    <p className="text-gray-500 dark:text-gray-400">Manager</p>
                    <p className="font-medium text-gray-900 dark:text-white">
                      {expense.managerName}
                    </p>
                  </div>
                  <div>
                    <p className="text-gray-500 dark:text-gray-400">Expense Date</p>
                    <p className="font-medium text-gray-900 dark:text-white">
                      {new Date(expense.expenseDate).toLocaleDateString()}
                    </p>
                  </div>
                  <div>
                    <p className="text-gray-500 dark:text-gray-400">Submitted</p>
                    <p className="font-medium text-gray-900 dark:text-white">
                      {new Date(expense.submittedAt).toLocaleDateString()}
                    </p>
                  </div>
                </div>
              </div>

              <button
                onClick={() => setSelectedExpense(expense)}
                className="p-2 hover:bg-gray-100 dark:hover:bg-gray-700 rounded-lg transition-colors"
              >
                <Eye className="w-5 h-5 text-gray-600 dark:text-gray-400" />
              </button>
            </div>
          </Card>
        ))}

        {filteredExpenses.length === 0 && (
          <Card className="p-12">
            <div className="text-center">
              <p className="text-gray-500 dark:text-gray-400">No expenses found</p>
            </div>
          </Card>
        )}
      </div>

      {/* Expense Detail Modal */}
      {selectedExpense && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4">
          <Card className="w-full max-w-2xl p-6 max-h-[90vh] overflow-y-auto animate-slide-in">
            <div className="flex justify-between items-start mb-6">
              <h3 className="text-xl font-bold text-gray-900 dark:text-white">
                Expense Details
              </h3>
              <button
                onClick={() => setSelectedExpense(null)}
                className="p-2 hover:bg-gray-100 dark:hover:bg-gray-700 rounded-lg"
              >
                ×
              </button>
            </div>

            <div className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <p className="text-sm text-gray-500 dark:text-gray-400">Amount</p>
                  <p className="text-2xl font-bold text-gray-900 dark:text-white">
                    ₹{selectedExpense.amount}
                  </p>
                </div>
                <div>
                  <p className="text-sm text-gray-500 dark:text-gray-400">Status</p>
                  <span className={`badge ${getStatusColor(selectedExpense.status)} mt-1`}>
                    {selectedExpense.status}
                  </span>
                </div>
              </div>

              <div>
                <p className="text-sm text-gray-500 dark:text-gray-400">Category</p>
                <p className="font-medium text-gray-900 dark:text-white">{selectedExpense.category}</p>
              </div>

              <div>
                <p className="text-sm text-gray-500 dark:text-gray-400">Description</p>
                <p className="text-gray-900 dark:text-white">{selectedExpense.description}</p>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <p className="text-sm text-gray-500 dark:text-gray-400">Employee</p>
                  <p className="font-medium text-gray-900 dark:text-white">
                    {selectedExpense.employeeName} ({selectedExpense.employeeId})
                  </p>
                </div>
                <div>
                  <p className="text-sm text-gray-500 dark:text-gray-400">Manager</p>
                  <p className="font-medium text-gray-900 dark:text-white">
                    {selectedExpense.managerName}
                  </p>
                </div>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <p className="text-sm text-gray-500 dark:text-gray-400">Expense Date</p>
                  <p className="font-medium text-gray-900 dark:text-white">
                    {new Date(selectedExpense.expenseDate).toLocaleDateString()}
                  </p>
                </div>
                <div>
                  <p className="text-sm text-gray-500 dark:text-gray-400">Submitted On</p>
                  <p className="font-medium text-gray-900 dark:text-white">
                    {new Date(selectedExpense.submittedAt).toLocaleString()}
                  </p>
                </div>
              </div>
            </div>

            <div className="mt-6">
              <Button variant="secondary" onClick={() => setSelectedExpense(null)} className="w-full">
                Close
              </Button>
            </div>
          </Card>
        </div>
      )}
    </div>
  );
};

export default ViewExpenses;