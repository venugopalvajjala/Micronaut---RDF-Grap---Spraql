import React, { useState, useEffect } from 'react';
import axios from 'axios';

const AmenityList = () => {
  const [amenities, setAmenities] = useState([]);
  const [form, setForm] = useState({ id: '', name: '', description: '' });
  const [editing, setEditing] = useState(false);

  useEffect(() => {
    fetchAmenities();
  }, []);

  const fetchAmenities = async () => {
    try {
      const response = await axios.get('/amenities');
      setAmenities(response.data);
    } catch (error) {
      console.error('Error fetching amenities:', error);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editing) {
        await axios.put(`/amenities/${form.id}`, form);
      } else {
        await axios.post('/amenities', form);
      }
      fetchAmenities();
      resetForm();
    } catch (error) {
      console.error('Error saving amenity:', error);
    }
  };

  const handleEdit = (amenity) => {
    setForm(amenity);
    setEditing(true);
  };

  const handleDelete = async (id) => {
    try {
      await axios.delete(`/amenities/${id}`);
      fetchAmenities();
    } catch (error) {
      console.error('Error deleting amenity:', error);
    }
  };

  const resetForm = () => {
    setForm({ id: '', name: '', description: '' });
    setEditing(false);
  };

  return (
    <div>
      <h2>Amenities</h2>
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Description</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {amenities.map(amenity => (
            <tr key={amenity.id}>
              <td>{amenity.id}</td>
              <td>{amenity.name}</td>
              <td>{amenity.description}</td>
              <td>
                <button onClick={() => handleEdit(amenity)}>Edit</button>
                <button onClick={() => handleDelete(amenity.id)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <h3>{editing ? 'Edit Amenity' : 'Add Amenity'}</h3>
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
          <label>Description:</label>
          <input
            type="text"
            value={form.description}
            onChange={(e) => setForm({...form, description: e.target.value})}
          />
        </div>
        <button type="submit">{editing ? 'Update' : 'Add'}</button>
        {editing && <button type="button" onClick={resetForm}>Cancel</button>}
      </form>
    </div>
  );
};

export default AmenityList;