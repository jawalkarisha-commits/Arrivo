
import axios from "axios";

const api = axios.create({
  baseURL: `${import.meta.env.VITE_API_BASE_URL || "http://localhost:8080"}/api`,
  headers: {
    "Content-Type": "application/json",
  },
});

// USERS
export const registerUser = (data, organizationId) =>
  api.post("/users", data, {
    params: organizationId ? { organizationId } : {},
  });

export const getUserByEmail = (email) =>
  api.get(`/users/email/${encodeURIComponent(email)}`);

export const getUsersByOrganization = (id) =>
  api.get(`/users/organization/${id}`);

// ORGANIZATIONS
export const registerOrganization = (data) =>
  api.post("/organizations", data);

export const getOrganizations = () =>
  api.get("/organizations");

export const getOrganization = (id) =>
  api.get(`/organizations/${id}`);

// PARCELS
export const getResidentParcels = (residentId) =>
  api.get(`/parcels/resident/${residentId}`);

export const getOrganizationParcels = (organizationId) =>
  api.get(`/parcels/organization/${organizationId}`);

export const registerParcel = (data, organizationId, residentId) =>
  api.post("/parcels", data, {
    params: { organizationId, residentId },
  });

export const trackParcel = (trackingNumber) =>
  api.get(`/parcels/track/${encodeURIComponent(trackingNumber)}`);

export const updateParcelStatus = (id, status) =>
  api.patch(`/parcels/${id}/status`, null, {
    params: { status },
  });

// DELIVERY BOOKINGS
export const getResidentBookings = (residentId) =>
  api.get(`/delivery-slots/resident/${residentId}`);

export const getOrganizationBookings = (organizationId) =>
  api.get(`/delivery-slots/organization/${organizationId}`);

export const bookDelivery = (data) =>
  api.post("/delivery-slots/book", null, {
    params: data,
  });

export const rescheduleBooking = (id, data) =>
  api.patch(`/delivery-slots/${id}/reschedule`, null, {
    params: data,
  });

export const cancelBooking = (id, residentId) =>
  api.patch(`/delivery-slots/${id}/cancel`, null, {
    params: { residentId },
  });

export const completeBooking = (id, deliveredTo) =>
  api.patch(`/delivery-slots/${id}/complete`, null, {
    params: { deliveredTo },
  });

// AVAILABILITY
export const getAvailability = (organizationId) =>
  api.get(`/delivery-slots/availability/organization/${organizationId}`);

export const getAvailabilityByDate = (organizationId, date) =>
  api.get(
    `/delivery-slots/availability/organization/${organizationId}/date/${date}`
  );

export const configureAvailability = (organizationId, data) =>
  api.post(
    `/delivery-slots/availability/organization/${organizationId}`,
    null,
    { params: data }
  );

export const deactivateAvailability = (organizationId, availabilityId) =>
  api.delete(
    `/delivery-slots/availability/organization/${organizationId}/${availabilityId}`
  );

export default api;
