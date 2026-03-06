import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  scenarios: {
    search_rooms: {
      executor: 'constant-arrival-rate',
      rate: 30,
      timeUnit: '1s',
      duration: '1m',
      preAllocatedVUs: 20,
      maxVUs: 50,
      exec: 'searchRooms',
    },
    create_bookings: {
      executor: 'constant-arrival-rate',
      rate: 10,
      timeUnit: '1s',
      duration: '1m',
      preAllocatedVUs: 10,
      maxVUs: 30,
      exec: 'createBooking',
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<300'],
  },
};

const BASE = 'http://localhost:8080';

export function searchRooms() {
  const res = http.get(
    `${BASE}/api/hotels/1/rooms/available?checkIn=2026-04-10&checkOut=2026-04-12&guests=2`
  );
  check(res, { 'search status 200': (r) => r.status === 200 });
  sleep(1);
}

export function createBooking() {
  const roomId = 101;
  const day = ((__VU + __ITER) % 10) + 15;
  const payload = JSON.stringify({
    roomId,
    guestName: `guest-${__VU}`,
    guestEmail: `guest-${__VU}-${Date.now()}@test.com`,
    checkIn: `2026-04-${String(day).padStart(2, '0')}`,
    checkOut: `2026-04-${String(day + 1).padStart(2, '0')}`,
    guests: 2,
  });

  const res = http.post(`${BASE}/api/bookings`, payload, {
    headers: { 'Content-Type': 'application/json' },
  });

  check(res, {
    'booking created or conflict': (r) => r.status === 201 || r.status === 409,
  });

  sleep(1);
}
