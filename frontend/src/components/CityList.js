import React, { useState, useEffect } from 'react';
import axios from 'axios';

const CityList = () => {
  const [cities, setCities] = useState([]);
  const [form, setForm] = useState({ id: '', name: '', country: '' });
  const [editing, setEditing] = useState(false);

  useEffect(() => {
    fetchCities();
  }, []);

  const fetchCities = async () => {
    try {
      const response = await axios.get('/cities');
      setCities(response.data);
    } catch (error) {
      console.error('Error fetching cities:', error);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editing) {
        await axios.put(`/cities/${form.id}`, form);
      } else {
        await axios.post('/cities', form);
      }
      fetchCities();
      resetForm();
    } catch (error) {
      console.error('Error saving city:', error);
    }
  };

  const handleEdit = (city) => {
    setForm(city);
    setEditing(true);
  };

  const handleDelete = async (id) => {
    try {
      await axios.delete(`/cities/${id}`);
      fetchCities();
    } catch (error) {
      console.error('Error deleting city:', error);
    }
  };

  const resetForm = () => {
    setForm({ id: '', name: '', country: '' });
    setEditing(false);
  };

  return (
    <div>
      <h2>Cities</h2>
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Country</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {cities.map(city => (
            <tr key={city.id}>
              <td>{city.id}</td>
              <td>{city.name}</td>
              <td>{city.country}</td>
              <td>
                <button onClick={() => handleEdit(city)}>Edit</button>
                <button onClick={() => handleDelete(city.id)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <h3>{editing ? 'Edit City' : 'Add City'}</h3>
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
          <label>Country:</label>
          <input
            type="text"
            value={form.country}
            onChange={(e) => setForm({...form, country: e.target.value})}
            required
          />
        </div>
        <button type="submit">{editing ? 'Update' : 'Add'}</button>
        {editing && <button type="button" onClick={resetForm}>Cancel</button>}
      </form>
    </div>
  );
};

export default CityList;