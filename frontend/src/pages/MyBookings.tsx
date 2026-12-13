import React, { useEffect, useState } from 'react';
import api from '../api/client';
import { Ticket, Calendar, DollarSign, XCircle } from 'lucide-react';

interface Booking {
  id: string;
  eventId: string;
  eventName: string;
  eventDateTime: string;
  tickets: number;
  totalPrice: number;
  bookingDateTime: string;
  status: 'CONFIRMED' | 'CANCELLED';
}

export const MyBookings: React.FC = () => {
  const [bookings, setBookings] = useState<Booking[]>([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  const fetchBookings = async () => {
    try {
      setLoading(true);
      const res = await api.get<Booking[]>('/bookings/me');
      setBookings(res.data);
    } catch (err: any) {
      setMessage({ type: 'error', text: 'Failed to load your bookings' });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchBookings();
  }, []);

  const handleCancel = async (bookingId: string) => {
    if (!window.confirm('Are you sure you want to cancel this booking?')) return;
    try {
      setMessage(null);
      await api.post(`/bookings/${bookingId}/cancel`);
      setMessage({ type: 'success', text: 'Booking cancelled successfully' });
      fetchBookings();
    } catch (err: any) {
      setMessage({ type: 'error', text: err.response?.data?.message || 'Cancellation failed' });
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="mb-8">
        <h1 className="text-3xl font-extrabold text-gray-900">My Bookings</h1>
        <p className="text-gray-600 mt-1">Manage your event ticket bookings and cancellations.</p>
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
        <div className="text-center py-12 text-gray-500">Loading your bookings...</div>
      ) : bookings.length === 0 ? (
        <div className="text-center py-12 bg-white rounded-xl border border-gray-200">
          <Ticket className="mx-auto h-12 w-12 text-gray-400" />
          <h3 className="mt-2 text-sm font-medium text-gray-900">No bookings yet</h3>
          <p className="mt-1 text-sm text-gray-500">Book tickets from the events dashboard to see them here.</p>
        </div>
      ) : (
        <div className="space-y-4">
          {bookings.map((booking) => {
            const isCancelled = booking.status === 'CANCELLED';
            const eventStarted = booking.eventDateTime ? new Date(booking.eventDateTime).getTime() <= Date.now() : false;
            const canCancel = !isCancelled && !eventStarted;

            return (
              <div key={booking.id} className="bg-white rounded-xl shadow-sm border border-gray-200 p-6 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
                <div className="space-y-2">
                  <div className="flex items-center space-x-3">
                    <h3 className="text-xl font-bold text-gray-900">{booking.eventName}</h3>
                    <span
                      className={`px-2.5 py-0.5 rounded-full text-xs font-semibold ${
                        booking.status === 'CONFIRMED' ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                      }`}
                    >
                      {booking.status}
                    </span>
                  </div>

                  <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 text-sm text-gray-600 pt-1">
                    <div className="flex items-center">
                      <Calendar className="h-4 w-4 mr-1.5 text-gray-400" />
                      <span>Event: {booking.eventDateTime ? new Date(booking.eventDateTime).toLocaleString() : 'N/A'}</span>
                    </div>
                    <div className="flex items-center">
                      <Ticket className="h-4 w-4 mr-1.5 text-gray-400" />
                      <span>Tickets: {booking.tickets}</span>
                    </div>
                    <div className="flex items-center">
                      <span className="font-semibold text-gray-900">Total: ₹{booking.totalPrice?.toFixed(2)}</span>
                    </div>
                  </div>
                  <p className="text-xs text-gray-400">Booked on: {new Date(booking.bookingDateTime).toLocaleString()}</p>
                </div>

                <div>
                  <button
                    onClick={() => handleCancel(booking.id)}
                    disabled={!canCancel}
                    className={`flex items-center space-x-1 px-4 py-2 rounded-md text-sm font-medium transition ${
                      canCancel
                        ? 'bg-red-50 text-red-600 hover:bg-red-100 border border-red-200'
                        : 'bg-gray-100 text-gray-400 cursor-not-allowed'
                    }`}
                  >
                    <XCircle className="h-4 w-4" />
                    <span>{isCancelled ? 'Cancelled' : eventStarted ? 'Event Started' : 'Cancel Booking'}</span>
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
