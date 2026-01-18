import React, { useState } from 'react';
import { Download, BarChart3, Users, Award, Calendar } from 'lucide-react';
import api from '../../../shared/services/api';
import Card from '../../../shared/components/Card';
import Button from '../../../shared/components/Button';

const Reports = () => {
  const [loading, setLoading] = useState(false);

  const downloadReport = async (endpoint, filename) => {
    setLoading(true);
    try {
      const response = await api.get(endpoint, {
        responseType: 'blob'
      });

      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', filename);
      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (error) {
      alert('Failed to download report');
    } finally {
      setLoading(false);
    }
  };

  const reports = [
    {
      title: 'Category Report',
      description: 'Expense breakdown by category with totals and averages',
      icon: BarChart3,
      color: 'from-blue-500 to-cyan-500',
      bgColor: 'bg-blue-50 dark:bg-blue-900/20',
      endpoint: '/reports/export/category',
      filename: 'Category_Report.xlsx'
    },
    {
      title: 'Employee Report',
      description: 'Individual employee expense summaries and statistics',
      icon: Users,
      color: 'from-purple-500 to-pink-500',
      bgColor: 'bg-purple-50 dark:bg-purple-900/20',
      endpoint: '/reports/export/employee',
      filename: 'Employee_Report.xlsx'
    },
    {
      title: 'Manager Report',
      description: 'Manager performance metrics and approval statistics',
      icon: Award,
      color: 'from-green-500 to-emerald-500',
      bgColor: 'bg-green-50 dark:bg-green-900/20',
      endpoint: '/reports/export/manager',
      filename: 'Manager_Report.xlsx'
    },
    {
      title: 'All Expenses',
      description: 'Complete expense report with all details',
      icon: Calendar,
      color: 'from-yellow-500 to-orange-500',
      bgColor: 'bg-yellow-50 dark:bg-yellow-900/20',
      endpoint: '/reports/export/expenses',
      filename: 'All_Expenses_Report.xlsx'
    }
  ];

  return (
    <div className="space-y-6">
      {/* Header */}
      <Card className="p-6">
        <h2 className="text-2xl font-bold text-gray-900 dark:text-white mb-2">
          Generate Reports
        </h2>
        <p className="text-gray-600 dark:text-gray-400">
          Download comprehensive Excel reports for analysis
        </p>
      </Card>

      {/* Reports Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        {reports.map((report, index) => (
          <Card key={index} hover gradient className="p-6">
            <div className="flex items-start gap-4">
              <div className={`p-4 rounded-xl ${report.bgColor}`}>
                <report.icon className={`w-8 h-8 bg-gradient-to-r ${report.color} bg-clip-text text-transparent`} />
              </div>

              <div className="flex-1">
                <h3 className="text-lg font-bold text-gray-900 dark:text-white mb-1">
                  {report.title}
                </h3>
                <p className="text-sm text-gray-600 dark:text-gray-400 mb-4">
                  {report.description}
                </p>

                <Button
                  variant="outline"
                  size="sm"
                  icon={<Download className="w-4 h-4" />}
                  onClick={() => downloadReport(report.endpoint, report.filename)}
                  loading={loading}
                >
                  Download Excel
                </Button>
              </div>
            </div>
          </Card>
        ))}
      </div>

      {/* Report Features */}
      <Card className="p-6">
        <h3 className="text-lg font-bold text-gray-900 dark:text-white mb-4">
          Report Features
        </h3>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div>
            <h4 className="font-semibold text-gray-900 dark:text-white mb-2">
              What's Included
            </h4>
            <ul className="space-y-2 text-sm text-gray-600 dark:text-gray-400">
              <li className="flex items-start gap-2">
                <span className="text-green-500 mt-0.5">✓</span>
                Professional Excel formatting with colored headers
              </li>
              <li className="flex items-start gap-2">
                <span className="text-green-500 mt-0.5">✓</span>
                Currency formatting (₹) for all amounts
              </li>
              <li className="flex items-start gap-2">
                <span className="text-green-500 mt-0.5">✓</span>
                Auto-sized columns for easy reading
              </li>
              <li className="flex items-start gap-2">
                <span className="text-green-500 mt-0.5">✓</span>
                Status breakdowns and calculations
              </li>
            </ul>
          </div>

          <div>
            <h4 className="font-semibold text-gray-900 dark:text-white mb-2">
              Use Cases
            </h4>
            <ul className="space-y-2 text-sm text-gray-600 dark:text-gray-400">
              <li className="flex items-start gap-2">
                <span className="text-blue-500 mt-0.5">→</span>
                Monthly financial summaries
              </li>
              <li className="flex items-start gap-2">
                <span className="text-blue-500 mt-0.5">→</span>
                Budget planning and forecasting
              </li>
              <li className="flex items-start gap-2">
                <span className="text-blue-500 mt-0.5">→</span>
                Employee performance reviews
              </li>
              <li className="flex items-start gap-2">
                <span className="text-blue-500 mt-0.5">→</span>
                Audit trails and compliance
              </li>
            </ul>
          </div>
        </div>
      </Card>
    </div>
  );
};

export default Reports;