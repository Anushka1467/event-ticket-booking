import React, { useEffect, useState } from 'react';
import api from '../api/client';
import { Search, MapPin, Tag, Calendar, Users, Ticket, Plus, Minus, RotateCcw } from 'lucide-react';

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

export const EventsDashboard: React.FC = () => {
  const [events, setEvents] = useState<Event[]>([]);
  const [loading, setLoading] = useState(true);
  
  // 7 Search Filters state
  const [searchName, setSearchName] = useState('');
  const [searchVenue, setSearchVenue] = useState('');
  const [searchCategory, setSearchCategory] = useState('');
  const [searchStartDate, setSearchStartDate] = useState('');
  const [searchEndDate, setSearchEndDate] = useState('');
  const [searchMinPrice, setSearchMinPrice] = useState('');
  const [searchMaxPrice, setSearchMaxPrice] = useState('');

  const [ticketCounts, setTicketCounts] = useState<{ [key: string]: number }>({});
  const [bookingLoading, setBookingLoading] = useState<{ [key: string]: boolean }>({});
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

  const handleSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage(null);

    // Validation
    if (searchStartDate && searchEndDate && new Date(searchStartDate) > new Date(searchEndDate)) {
      setMessage({ type: 'error', text: 'Start date cannot be after end date' });
      return;
    }
    if (searchMinPrice && searchMaxPrice && parseFloat(searchMinPrice) > parseFloat(searchMaxPrice)) {
      setMessage({ type: 'error', text: 'Minimum price cannot be greater than maximum price' });
      return;
    }

    try {
      setLoading(true);
      const params = new URLSearchParams();
      if (searchName.trim()) params.append('name', searchName.trim());
      if (searchVenue.trim()) params.append('venue', searchVenue.trim());
      if (searchCategory.trim()) params.append('category', searchCategory.trim());
      if (searchStartDate) params.append('startDate', new Date(searchStartDate).toISOString());
      if (searchEndDate) params.append('endDate', new Date(searchEndDate).toISOString());
      if (searchMinPrice) params.append('minPrice', searchMinPrice);
      if (searchMaxPrice) params.append('maxPrice', searchMaxPrice);

      const res = await api.get<Event[]>(`/events/search?${params.toString()}`);
      setEvents(res.data);
    } catch (err: any) {
      setMessage({ type: 'error', text: err.response?.data?.message || 'Search failed' });
    } finally {
      setLoading(false);
    }
  };

  const handleReset = () => {
    setSearchName('');
    setSearchVenue('');
    setSearchCategory('');
    setSearchStartDate('');
    setSearchEndDate('');
    setSearchMinPrice('');
    setSearchMaxPrice('');
    setMessage(null);
    fetchEvents();
  };

  const handleBook = async (eventId: string, maxSeats: number) => {
    const rawCount = ticketCounts[eventId] !== undefined ? ticketCounts[eventId] : 1;
    const count = Math.min(Math.max(1, rawCount), maxSeats);

    if (count > maxSeats) {
      setMessage({ type: 'error', text: 'Requested ticket count exceeds available seats' });
      return;
    }

    try {
      setMessage(null);
      setBookingLoading((prev) => ({ ...prev, [eventId]: true }));
      await api.post(`/events/${eventId}/book`, { tickets: count });
      setMessage({ type: 'success', text: `Successfully booked ${count} ticket(s)!` });
      fetchEvents();
    } catch (err: any) {
      setMessage({ type: 'error', text: err.response?.data?.message || 'Booking failed' });
    } finally {
      setBookingLoading((prev) => ({ ...prev, [eventId]: false }));
    }
  };

  const handleQuantityChange = (eventId: string, delta: number, maxSeats: number) => {
    const current = ticketCounts[eventId] !== undefined ? ticketCounts[eventId] : 1;
    const updated = Math.min(Math.max(1, current + delta), maxSeats);
    setTicketCounts({ ...ticketCounts, [eventId]: updated });
  };

  const handleQuantityInput = (eventId: string, value: string, maxSeats: number) => {
    const parsed = parseInt(value, 10);
    const val = isNaN(parsed) ? 1 : Math.min(Math.max(1, parsed), maxSeats);
    setTicketCounts({ ...ticketCounts, [eventId]: val });
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4">
        <div>
          <h1 className="text-3xl font-extrabold text-gray-900">Upcoming Events</h1>
          <p className="text-gray-600 mt-1">Discover, search, and book tickets for amazing events.</p>
        </div>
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

      {/* 7-Criteria Search & Filter Form */}
      <form onSubmit={handleSearch} className="bg-white p-6 rounded-xl shadow-sm border border-gray-200 mb-8 space-y-4">
        <h3 className="text-sm font-bold text-gray-800 uppercase tracking-wider mb-2">Advanced Event Search & Filters</h3>
        
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div>
            <label className="block text-xs font-semibold text-gray-600 uppercase tracking-wider mb-1">Event Name</label>
            <input
              type="text"
              value={searchName}
              onChange={(e) => setSearchName(e.target.value)}
              placeholder="e.g. Music Festival"
              className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-600 uppercase tracking-wider mb-1">Venue</label>
            <input
              type="text"
              value={searchVenue}
              onChange={(e) => setSearchVenue(e.target.value)}
              placeholder="e.g. Stadium Arena"
              className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-600 uppercase tracking-wider mb-1">Category</label>
            <input
              type="text"
              value={searchCategory}
              onChange={(e) => setSearchCategory(e.target.value)}
              placeholder="e.g. Music"
              className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-600 uppercase tracking-wider mb-1">Start Date</label>
            <input
              type="datetime-local"
              value={searchStartDate}
              onChange={(e) => setSearchStartDate(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-600 uppercase tracking-wider mb-1">End Date</label>
            <input
              type="datetime-local"
              value={searchEndDate}
              onChange={(e) => setSearchEndDate(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-600 uppercase tracking-wider mb-1">Min Price (₹)</label>
            <input
              type="number"
              step="0.01"
              min="0"
              value={searchMinPrice}
              onChange={(e) => setSearchMinPrice(e.target.value)}
              placeholder="0"
              className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-600 uppercase tracking-wider mb-1">Max Price (₹)</label>
            <input
              type="number"
              step="0.01"
              min="0"
              value={searchMaxPrice}
              onChange={(e) => setSearchMaxPrice(e.target.value)}
              placeholder="10000"
              className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>

          <div className="flex items-end space-x-2">
            <button
              type="submit"
              className="flex-1 bg-indigo-600 text-white px-4 py-2 rounded-md text-sm font-medium hover:bg-indigo-700 transition flex items-center justify-center space-x-1"
            >
              <Search className="h-4 w-4 mr-1" />
              <span>Search</span>
            </button>
            <button
              type="button"
              onClick={handleReset}
              className="bg-gray-100 text-gray-700 px-3 py-2 rounded-md text-sm font-medium hover:bg-gray-200 transition flex items-center justify-center"
              title="Reset Filters"
            >
              <RotateCcw className="h-4 w-4" />
            </button>
          </div>
        </div>
      </form>

      {loading ? (
        <div className="text-center py-12 text-gray-500">Loading events...</div>
      ) : events.length === 0 ? (
        <div className="text-center py-12 bg-white rounded-xl border border-gray-200">
          <Calendar className="mx-auto h-12 w-12 text-gray-400" />
          <h3 className="mt-2 text-sm font-medium text-gray-900">No events found</h3>
          <p className="mt-1 text-sm text-gray-500">Try adjusting your search filters or check back later.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {events.map((event) => {
            const isStarted = new Date(event.dateTime).getTime() <= Date.now();
            const isSoldOut = event.seatsAvailable <= 0;
            const count = ticketCounts[event.id] !== undefined ? ticketCounts[event.id] : 1;
            const validCount = Math.min(Math.max(1, count), event.seatsAvailable);
            const totalPrice = event.ticketPrice * validCount;
            const isBooking = bookingLoading[event.id] || false;

            return (
              <div key={event.id} className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden flex flex-col justify-between hover:shadow-md transition">
                <div className="p-6">
                  <div className="flex justify-between items-start mb-3">
                    <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-indigo-100 text-indigo-800">
                      <Tag className="h-3 w-3 mr-1" />
                      {event.category}
                    </span>
                    <span className="text-xs font-mono text-gray-500">{event.eventCode}</span>
                  </div>

                  <h3 className="text-xl font-bold text-gray-900 mb-2">{event.name}</h3>

                  <div className="space-y-2 text-sm text-gray-600 mb-4">
                    <div className="flex items-center">
                      <MapPin className="h-4 w-4 mr-2 text-gray-400 flex-shrink-0" />
                      <span>{event.venue}</span>
                    </div>
                    <div className="flex items-center">
                      <Calendar className="h-4 w-4 mr-2 text-gray-400 flex-shrink-0" />
                      <span>{new Date(event.dateTime).toLocaleString()}</span>
                    </div>
                    <div className="flex items-center justify-between pt-2 border-t border-gray-100">
                      <div>
                        <span className="text-xs text-gray-500 block">Price per ticket</span>
                        <span className="font-semibold text-gray-900">₹{event.ticketPrice.toFixed(2)}</span>
                      </div>
                      <span className={`flex items-center text-xs font-medium ${isSoldOut ? 'text-red-600' : 'text-green-600'}`}>
                        <Users className="h-4 w-4 mr-1" />
                        {isSoldOut ? 'Sold Out' : `${event.seatsAvailable} seats available`}
                      </span>
                    </div>
                    <div className="flex items-center justify-between pt-1 bg-indigo-50 px-3 py-2 rounded-lg">
                      <span className="text-xs font-semibold text-indigo-900">Total Price ({validCount} tickets):</span>
                      <span className="font-bold text-indigo-900">₹{totalPrice.toFixed(2)}</span>
                    </div>
                  </div>
                </div>

                <div className="bg-gray-50 px-6 py-4 border-t border-gray-100 flex items-center justify-between">
                  <div className="flex items-center space-x-1">
                    <label className="text-xs font-medium text-gray-600 mr-1">Qty:</label>
                    <button
                      type="button"
                      disabled={isStarted || isSoldOut || isBooking || validCount <= 1}
                      onClick={() => handleQuantityChange(event.id, -1, event.seatsAvailable)}
                      className="p-1 rounded bg-gray-200 hover:bg-gray-300 disabled:opacity-40 transition"
                    >
                      <Minus className="h-3 w-3 text-gray-700" />
                    </button>
                    <input
                      type="number"
                      min="1"
                      max={event.seatsAvailable}
                      disabled={isStarted || isSoldOut || isBooking}
                      value={validCount}
                      onChange={(e) => handleQuantityInput(event.id, e.target.value, event.seatsAvailable)}
                      className="w-14 text-center px-1 py-1 border border-gray-300 rounded text-sm focus:outline-none focus:ring-indigo-500"
                    />
                    <button
                      type="button"
                      disabled={isStarted || isSoldOut || isBooking || validCount >= event.seatsAvailable}
                      onClick={() => handleQuantityChange(event.id, 1, event.seatsAvailable)}
                      className="p-1 rounded bg-gray-200 hover:bg-gray-300 disabled:opacity-40 transition"
                    >
                      <Plus className="h-3 w-3 text-gray-700" />
                    </button>
                  </div>

                  <button
                    onClick={() => handleBook(event.id, event.seatsAvailable)}
                    disabled={isStarted || isSoldOut || isBooking}
                    className="flex items-center space-x-1 bg-indigo-600 text-white px-4 py-2 rounded-md text-sm font-medium hover:bg-indigo-700 transition disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    <Ticket className="h-4 w-4" />
                    <span>{isStarted ? 'Started' : isSoldOut ? 'Sold Out' : isBooking ? 'Booking...' : 'Book Now'}</span>
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};
