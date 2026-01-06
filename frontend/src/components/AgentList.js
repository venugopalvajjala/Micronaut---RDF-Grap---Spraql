import React, { useState, useEffect } from 'react';
import axios from 'axios';

const AgentList = () => {
  const [agents, setAgents] = useState([]);
  const [form, setForm] = useState({ id: '', name: '', email: '', phone: '' });
  const [editing, setEditing] = useState(false);

  useEffect(() => {
    fetchAgents();
  }, []);

  const fetchAgents = async () => {
    try {
      const response = await axios.get('/agents');
      setAgents(response.data);
    } catch (error) {
      console.error('Error fetching agents:', error);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editing) {
        await axios.put(`/agents/${form.id}`, form);
      } else {
        await axios.post('/agents', form);
      }
      fetchAgents();
      resetForm();
    } catch (error) {
      console.error('Error saving agent:', error);
    }
  };

  const handleEdit = (agent) => {
    setForm(agent);
    setEditing(true);
  };

  const handleDelete = async (id) => {
    try {
      await axios.delete(`/agents/${id}`);
      fetchAgents();
    } catch (error) {
      console.error('Error deleting agent:', error);
    }
  };

  const resetForm = () => {
    setForm({ id: '', name: '', email: '', phone: '' });
    setEditing(false);
  };

  return (
    <div>
      <h2>Agents</h2>
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Email</th>
            <th>Phone</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {agents.map(agent => (
            <tr key={agent.id}>
              <td>{agent.id}</td>
              <td>{agent.name}</td>
              <td>{agent.email}</td>
              <td>{agent.phone}</td>
              <td>
                <button onClick={() => handleEdit(agent)}>Edit</button>
                <button onClick={() => handleDelete(agent.id)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <h3>{editing ? 'Edit Agent' : 'Add Agent'}</h3>
      <form onSubmit={handleSubmit}>
        <div>
          <label>ID:</label>
          <input
            type="text"
            value={form.id}
            onChange={(e) => setForm({...form, id: e.target.value})}
            required
            disabled={editing}
          />
        </div>
        <div>
          <label>Name:</label>
          <input
            type="text"
            value={form.name}
            onChange={(e) => setForm({...form, name: e.target.value})}
            required
          />
        </div>
        <div>
          <label>Email:</label>
          <input
            type="email"
            value={form.email}
            onChange={(e) => setForm({...form, email: e.target.value})}
            required
          />
        </div>
        <div>
          <label>Phone:</label>
          <input
            type="text"
            value={form.phone}
            onChange={(e) => setForm({...form, phone: e.target.value})}
          />
        </div>
        <button type="submit">{editing ? 'Update' : 'Add'}</button>
        {editing && <button type="button" onClick={resetForm}>Cancel</button>}
      </form>
    </div>
  );
};

export default AgentList;