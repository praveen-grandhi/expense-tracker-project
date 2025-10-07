import React, { useEffect, useState } from "react";
import axios from "axios";
import "./App.css";

export default function App() {
  const API = "http://localhost:9090/api";

  // States
  const [accounts, setAccounts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [expenses, setExpenses] = useState([]);
  const [report, setReport] = useState({});
  const [form, setForm] = useState({
    amount: "",
    description: "",
    accountId: "",
    categoryId: "",
  });
  const [newAccount, setNewAccount] = useState("");
  const [newCategory, setNewCategory] = useState("");

  // Load data
  useEffect(() => {
    loadAccounts();
    loadCategories();
    loadExpenses();
    loadReport();
  }, []);

  const loadAccounts = async () => {
    const res = await axios.get(`${API}/accounts`);
    setAccounts(res.data);
  };

  const loadCategories = async () => {
    const res = await axios.get(`${API}/categories`);
    setCategories(res.data);
  };

  const loadExpenses = async () => {
    const res = await axios.get(`${API}/expenses`);
    setExpenses(res.data);
  };

  const loadReport = async () => {
    const res = await axios.get(`${API}/expenses/report/sum-by-category`);
    setReport(res.data);
  };

  // Add Expense
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.amount || !form.accountId || !form.categoryId) {
      alert("Please fill all fields");
      return;
    }
    const payload = {
      amount: parseFloat(form.amount),
      description: form.description,
      account: { id: parseInt(form.accountId) },
      category: { id: parseInt(form.categoryId) },
    };
    await axios.post(`${API}/expenses`, payload);
    setForm({ amount: "", description: "", accountId: "", categoryId: "" });
    loadExpenses();
    loadReport();
    loadAccounts();
  };

  // Add new Account
  const addAccount = async () => {
    if (!newAccount) return;
    await axios.post(`${API}/accounts`, { name: newAccount, balance: 0 });
    setNewAccount("");
    loadAccounts();
  };

  // Add new Category
  const addCategory = async () => {
    if (!newCategory) return;
    await axios.post(`${API}/categories`, { name: newCategory });
    setNewCategory("");
    loadCategories();
  };

  // Export CSV
  const exportCsv = () => {
    window.open(`${API}/expenses/export/csv`, "_blank");
  };

  return (
    <div className="container">
      <h1>💰 Expense Tracker</h1>

      {/* Manage Accounts */}
      <div className="section">
        <h2>🏦 Accounts</h2>
        <input
          type="text"
          placeholder="New account name"
          value={newAccount}
          onChange={(e) => setNewAccount(e.target.value)}
        />
        <button onClick={addAccount}>Add Account</button>
        <ul>
          {accounts.map((a) => (
            <li key={a.id}>
              {a.name} (Balance: ₹{a.balance})
            </li>
          ))}
        </ul>
      </div>

      {/* Manage Categories */}
      <div className="section">
        <h2>📂 Categories</h2>
        <input
          type="text"
          placeholder="New category name"
          value={newCategory}
          onChange={(e) => setNewCategory(e.target.value)}
        />
        <button onClick={addCategory}>Add Category</button>
        <ul>
          {categories.map((c) => (
            <li key={c.id}>{c.name}</li>
          ))}
        </ul>
      </div>

      {/* Add Expense */}
      <div className="section">
        <h2>➕ Add Expense</h2>
        <form className="form" onSubmit={handleSubmit}>
          <input
            type="number"
            placeholder="Amount"
            value={form.amount}
            onChange={(e) => setForm({ ...form, amount: e.target.value })}
          />
          <input
            type="text"
            placeholder="Description"
            value={form.description}
            onChange={(e) => setForm({ ...form, description: e.target.value })}
          />
          <select
            value={form.accountId}
            onChange={(e) => setForm({ ...form, accountId: e.target.value })}
          >
            <option value="">Select Account</option>
            {accounts.map((a) => (
              <option key={a.id} value={a.id}>
                {a.name} (₹{a.balance})
              </option>
            ))}
          </select>
          <select
            value={form.categoryId}
            onChange={(e) => setForm({ ...form, categoryId: e.target.value })}
          >
            <option value="">Select Category</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name}
              </option>
            ))}
          </select>
          <button type="submit">Add Expense</button>
        </form>
      </div>

      {/* Expenses Table */}
      <div className="section">
        <h2>📋 Expenses</h2>
        <table>
          <thead>
            <tr>
              <th>Amount</th>
              <th>Description</th>
              <th>Category</th>
              <th>Account</th>
              <th>Date</th>
            </tr>
          </thead>
          <tbody>
            {expenses.map((e) => (
              <tr key={e.id}>
                <td>₹{e.amount}</td>
                <td>{e.description}</td>
                <td>{e.category ? e.category.name : "-"}</td>
                <td>{e.account ? e.account.name : "-"}</td>
                <td>{new Date(e.dateTime).toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Report */}
      <div className="section">
        <h2>📊 Report (Sum by Category)</h2>
        <ul>
          {Object.keys(report).map((cat) => (
            <li key={cat}>
              {cat}: ₹{report[cat]}
            </li>
          ))}
        </ul>
      </div>

      {/* CSV Export */}
      <div className="section">
        <button className="export-btn" onClick={exportCsv}>
          ⬇ Export CSV
        </button>
      </div>
    </div>
  );
}
