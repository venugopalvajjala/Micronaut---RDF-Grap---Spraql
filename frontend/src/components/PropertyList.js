import React, { useState, useEffect } from 'react';
import axios from 'axios';

const PropertyList = () => {
  const [properties, setProperties] = useState([]);
  const [cities, setCities] = useState([]);
  const [agents, setAgents] = useState([]);
  const [amenities, setAmenities] = useState([]);
  const [form, setForm] = useState({
    id: '',
    name: '',
    description: '',
    price: 0,
    cityId: '',
    agentId: '',
    amenityIds: []
  });
  const [editing, setEditing] = useState(false);

  useEffect(() => {
    fetchProperties();
    fetchCities();
    fetchAgents();
    fetchAmenities();
  }, []);

  const fetchProperties = async () => {
    try {
      const response = await axios.get('/properties');
      setProperties(response.data);
    } catch (error) {
      console.error('Error fetching properties:', error);
    }
  };

  const fetchCities = async () => {
    try {
      const response = await axios.get('/cities');
      setCities(response.data);
    } catch (error) {
      console.error('Error fetching cities:', error);
    }
  };

  const fetchAgents = async () => {
    try {
      const response = await axios.get('/agents');
      setAgents(response.data);
    } catch (error) {
      console.error('Error fetching agents:', error);
    }
  };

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
        await axios.put(`/properties/${form.id}`, form);
      } else {
        await axios.post('/properties', form);
      }
      fetchProperties();
      resetForm();
    } catch (error) {
      console.error('Error saving property:', error);
    }
  };

  const handleEdit = (property) => {
    setForm(property);
    setEditing(true);
  };

  const handleDelete = async (id) => {
    try {
      await axios.delete(`/properties/${id}`);
      fetchProperties();
    } catch (error) {
      console.error('Error deleting property:', error);
    }
  };

  const resetForm = () => {
    setForm({
      id: '',
      name: '',
      description: '',
      price: 0,
      cityId: '',
      agentId: '',
      amenityIds: []
    });
    setEditing(false);
  };

  const handleAmenityChange = (amenityId) => {
    setForm(prev => ({
      ...prev,
      amenityIds: prev.amenityIds.includes(amenityId)
        ? prev.amenityIds.filter(id => id !== amenityId)
        : [...prev.amenityIds, amenityId]
    }));
  };

  return (
    <div>
      <h2>Properties</h2>
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Description</th>
            <th>Price</th>
            <th>City</th>
            <th>Agent</th>
            <th>Amenities</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {properties.map(property => (
            <tr key={property.id}>
              <td>{property.id}</td>
              <td>{property.name}</td>
              <td>{property.description}</td>
              <td>{property.price}</td>
              <td>{cities.find(c => c.id === property.cityId)?.name}</td>
              <td>{agents.find(a => a.id === property.agentId)?.name}</td>
              <td>{property.amenityIds?.map(id => amenities.find(a => a.id === id)?.name).join(', ')}</td>
              <td>
                <button onClick={() => handleEdit(property)}>Edit</button>
                <button onClick={() => handleDelete(property.id)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <h3>{editing ? 'Edit Property' : 'Add Property'}</h3>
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
        <div>
          <label>Price:</label>
          <input
            type="number"
            value={form.price}
            onChange={(e) => setForm({...form, price: parseFloat(e.target.value)})}
            required
          />
        </div>
        <div>
          <label>City:</label>
          <select
            value={form.cityId}
            onChange={(e) => setForm({...form, cityId: e.target.value})}
            required
          >
            <option value="">Select City</option>
            {cities.map(city => (
              <option key={city.id} value={city.id}>{city.name}</option>
            ))}
          </select>
        </div>
        <div>
          <label>Agent:</label>
          <select
            value={form.agentId}
            onChange={(e) => setForm({...form, agentId: e.target.value})}
            required
          >
            <option value="">Select Agent</option>
            {agents.map(agent => (
              <option key={agent.id} value={agent.id}>{agent.name}</option>
            ))}
          </select>
        </div>
        <div>
          <label>Amenities:</label>
          {amenities.map(amenity => (
            <div key={amenity.id}>
              <input
                type="checkbox"
                checked={form.amenityIds.includes(amenity.id)}
                onChange={() => handleAmenityChange(amenity.id)}
              />
              {amenity.name}
            </div>
          ))}
        </div>
        <button type="submit">{editing ? 'Update' : 'Add'}</button>
        {editing && <button type="button" onClick={resetForm}>Cancel</button>}
      </form>
    </div>
  );
};

export default PropertyList;