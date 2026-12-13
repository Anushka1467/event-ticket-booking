import React, { useEffect, useState } from 'react';
import api from '../api/client';
import { Plus, Trash2, Edit2, Users, Calendar, DollarSign, MapPin, Tag } from 'lucide-react';

interface Event {
  id: string;
  eventCode: string;
  name: string;
  venue: string;
  category: string;
  dateTime: string;
  ticketPrice: number;
  seatsAvailable: number;
}

export const AdminDashboard: React.FC = () => {
  const [events, setEvents] = useState<Event[]>([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [editingEventId, setEditingEventId] = useState<string | null>(null);

  // Form state
  const [eventCode, setEventCode] = useState('');
  const [name, setName] = useState('');
  const [venue, setVenue] = useState('');
  const [category, setCategory] = useState('');
  const [dateTime, setDateTime] = useState('');
  const [ticketPrice, setTicketPrice] = useState('');
  const [seatsAvailable, setSeatsAvailable] = useState('');

  // Add seats modal state
  const [showSeatsModal, setShowSeatsModal] = useState(false);
  const [seatsEventId, setSeatsEventId] = useState<string | null>(null);
  const [additionalSeats, setAdditionalSeats] = useState('');

  const [message, setMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  const fetchEvents = async () => {
    try {
      setLoading(true);
      const res = await api.get<Event[]>('/events');
      setEvents(res.data);
    } catch (err: any) {
      setMessage({ type: 'error', text: 'Failed to load events' });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchEvents();
  }, []);

  const resetForm = () => {
    setEventCode('');
    setName('');
    setVenue('');
    setCategory('');
    setDateTime('');
    setTicketPrice('');
    setSeatsAvailable('');
    setEditingEventId(null);
    setShowModal(false);
  };

  const handleOpenCreate = () => {
    resetForm();
    setShowModal(true);
  };

  const handleOpenEdit = (event: Event) => {
    setEditingEventId(event.id);
    setEventCode(event.eventCode);
    setName(event.name);
    setVenue(event.venue);
    setCategory(event.category);
    // Format Instant to datetime-local string YYYY-MM-DDThh:mm
    const dt = new Date(event.dateTime);
    const tzOffset = dt.getTimezoneOffset() * 60000;
    const localIso = new Date(dt.getTime() - tzOffset).toISOString().slice(0, 16);
    setDateTime(localIso);
    setTicketPrice(event.ticketPrice.toString());
    setSeatsAvailable(event.seatsAvailable.toString());
    setShowModal(true);
  };

  const handleSubmitEvent = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      setMessage(null);
      const payload = {
        eventCode,
        name,
        venue,
        category,
        dateTime: new Date(dateTime).toISOString(),
        ticketPrice: parseFloat(ticketPrice),
        seatsAvailable: parseInt(seatsAvailable),
      };

      if (editingEventId) {
        await api.put(`/events/${editingEventId}`, payload);
        setMessage({ type: 'success', text: 'Event updated successfully' });
      } else {
        await api.post('/events', payload);
        setMessage({ type: 'success', text: 'Event created successfully' });
      }

      resetForm();
      fetchEvents();
    } catch (err: any) {
      setMessage({ type: 'error', text: err.response?.data?.message || 'Operation failed' });
    }
  };

  const handleDelete = async (id: string) => {
    if (!window.confirm('Are you sure you want to delete this event?')) return;
    try {
      setMessage(null);
      await api.delete(`/events/${id}`);
      setMessage({ type: 'success', text: 'Event deleted successfully' });
      fetchEvents();
    } catch (err: any) {
      setMessage({ type: 'error', text: err.response?.data?.message || 'Delete failed' });
    }
  };

  const handleAddSeatsSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!seatsEventId) return;
    try {
      setMessage(null);
      await api.post(`/events/${seatsEventId}/add-seats`, {
        seats: parseInt(additionalSeats),
      });
      setMessage({ type: 'success', text: 'Seats added successfully' });
      setShowSeatsModal(false);
      setSeatsEventId(null);
      setAdditionalSeats('');
      fetchEvents();
    } catch (err: any) {
      setMessage({ type: 'error', text: err.response?.data?.message || 'Failed to add seats' });
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="flex justify-between items-center mb-8">
        <div>
          <h1 className="text-3xl font-extrabold text-gray-900">Admin Dashboard</h1>
          <p className="text-gray-600 mt-1">Manage events, pricing, seats, and inventory.</p>
        </div>
        <button
          onClick={handleOpenCreate}
          className="flex items-center space-x-1 bg-indigo-600 text-white px-4 py-2.5 rounded-lg text-sm font-medium hover:bg-indigo-700 transition shadow-sm"
        >
          <Plus className="h-5 w-5 mr-1" />
          <span>Create Event</span>
        </button>
      </div>

      {message && (
        <div
          className={`p-4 mb-6 rounded-lg text-sm ${
            message.type === 'success' ? 'bg-green-50 text-green-800 border border-green-200' : 'bg-red-50 text-red-800 border border-red-200'
          }`}
        >
          {message.text}
        </div>
      )}

      {loading ? (
        <div className="text-center py-12 text-gray-500">Loading events...</div>
      ) : (
        <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Event / Code</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Category & Venue</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Date & Time</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Price & Seats</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-600 uppercase tracking-wider">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {events.map((event) => (
                  <tr key={event.id} className="hover:bg-gray-50 transition">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="font-bold text-gray-900">{event.name}</div>
                      <div className="text-xs font-mono text-gray-500">{event.eventCode}</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm text-gray-900">{event.category}</div>
                      <div className="text-xs text-gray-500">{event.venue}</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-600">
                      {new Date(event.dateTime).toLocaleString()}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm font-semibold text-gray-900">₹{event.ticketPrice.toFixed(2)}</div>
                      <div className="text-xs text-green-600 font-medium">{event.seatsAvailable} seats available</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium space-x-2">
                      <button
                        onClick={() => {
                          setSeatsEventId(event.id);
                          setShowSeatsModal(true);
                        }}
                        className="text-green-600 hover:text-green-900 bg-green-50 px-2.5 py-1 rounded text-xs font-semibold transition"
                      >
                        + Add Seats
                      </button>
                      <button
                        onClick={() => handleOpenEdit(event)}
                        className="text-indigo-600 hover:text-indigo-900 bg-indigo-50 px-2.5 py-1 rounded text-xs font-semibold transition"
                      >
                        Edit
                      </button>
                      <button
                        onClick={() => handleDelete(event.id)}
                        className="text-red-600 hover:text-red-900 bg-red-50 px-2.5 py-1 rounded text-xs font-semibold transition"
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Create / Edit Event Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-xl shadow-xl max-w-lg w-full p-6">
            <h3 className="text-xl font-bold text-gray-900 mb-4">
              {editingEventId ? 'Edit Event' : 'Create New Event'}
            </h3>
            <form onSubmit={handleSubmitEvent} className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-semibold text-gray-600 uppercase mb-1">Event Code</label>
                  <input
                    type="text"
                    required
                    value={eventCode}
                    onChange={(e) => setEventCode(e.target.value)}
                    placeholder="EVT-001"
                    className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:ring-indigo-500 focus:border-indigo-500"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-gray-600 uppercase mb-1">Category</label>
                  <input
                    type="text"
                    required
                    value={category}
                    onChange={(e) => setCategory(e.target.value)}
                    placeholder="Music"
                    className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:ring-indigo-500 focus:border-indigo-500"
                  />
                </div>
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-600 uppercase mb-1">Event Name</label>
                <input
                  type="text"
                  required
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  placeholder="Rock Concert"
                  className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:ring-indigo-500 focus:border-indigo-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-600 uppercase mb-1">Venue</label>
                <input
                  type="text"
                  required
                  value={venue}
                  onChange={(e) => setVenue(e.target.value)}
                  placeholder="Stadium Arena"
                  className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:ring-indigo-500 focus:border-indigo-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-600 uppercase mb-1">Date & Time</label>
                <input
                  type="datetime-local"
                  required
                  value={dateTime}
                  onChange={(e) => setDateTime(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:ring-indigo-500 focus:border-indigo-500"
                />
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-semibold text-gray-600 uppercase mb-1">Ticket Price (₹)</label>
                  <input
                    type="number"
                    step="0.01"
                    min="0"
                    required
                    value={ticketPrice}
                    onChange={(e) => setTicketPrice(e.target.value)}
                    placeholder="49.99"
                    className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:ring-indigo-500 focus:border-indigo-500"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-gray-600 uppercase mb-1">Seats Available</label>
                  <input
                    type="number"
                    min="0"
                    required
                    value={seatsAvailable}
                    onChange={(e) => setSeatsAvailable(e.target.value)}
                    placeholder="100"
                    className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:ring-indigo-500 focus:border-indigo-500"
                  />
                </div>
              </div>

              <div className="flex justify-end space-x-3 pt-4">
                <button
                  type="button"
                  onClick={resetForm}
                  className="bg-gray-100 text-gray-700 px-4 py-2 rounded-md text-sm font-medium hover:bg-gray-200 transition"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="bg-indigo-600 text-white px-4 py-2 rounded-md text-sm font-medium hover:bg-indigo-700 transition"
                >
                  {editingEventId ? 'Update Event' : 'Create Event'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Add Seats Modal */}
      {showSeatsModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-xl shadow-xl max-w-sm w-full p-6">
            <h3 className="text-xl font-bold text-gray-900 mb-4">Add Available Seats</h3>
            <form onSubmit={handleAddSeatsSubmit} className="space-y-4">
              <div>
                <label className="block text-xs font-semibold text-gray-600 uppercase mb-1">Number of Seats to Add</label>
                <input
                  type="number"
                  min="1"
                  required
                  value={additionalSeats}
                  onChange={(e) => setAdditionalSeats(e.target.value)}
                  placeholder="50"
                  className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:ring-indigo-500 focus:border-indigo-500"
                />
              </div>

              <div className="flex justify-end space-x-3 pt-4">
                <button
                  type="button"
                  onClick={() => setShowSeatsModal(false)}
                  className="bg-gray-100 text-gray-700 px-4 py-2 rounded-md text-sm font-medium hover:bg-gray-200 transition"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="bg-indigo-600 text-white px-4 py-2 rounded-md text-sm font-medium hover:bg-indigo-700 transition"
                >
                  Add Seats
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
