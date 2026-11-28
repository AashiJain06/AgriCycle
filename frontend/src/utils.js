export const inr = (n) =>
  '₹' + Number(n ?? 0).toLocaleString('en-IN', { maximumFractionDigits: 2 });

export const num = (n, d = 1) =>
  Number(n ?? 0).toLocaleString('en-IN', { maximumFractionDigits: d });

export const fmtDate = (d) => (d ? new Date(d).toLocaleDateString('en-IN') : '-');

export const STATES = [
  'Andhra Pradesh', 'Bihar', 'Chhattisgarh', 'Gujarat', 'Haryana', 'Himachal Pradesh', 'Jharkhand',
  'Karnataka', 'Kerala', 'Madhya Pradesh', 'Maharashtra', 'Odisha', 'Punjab', 'Rajasthan',
  'Tamil Nadu', 'Telangana', 'Uttar Pradesh', 'Uttarakhand', 'West Bengal', 'Delhi',
];

export const PAYMENT_METHODS = ['UPI', 'Bank Transfer', 'Cash on Pickup'];
export const VEHICLES = ['Tractor Trolley', 'Mini Truck', 'Truck', 'Tempo'];
export const SLOTS = ['6 AM - 9 AM', '9 AM - 12 PM', '12 PM - 3 PM', '3 PM - 6 PM'];
