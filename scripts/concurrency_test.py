import requests
from concurrent.futures import ThreadPoolExecutor
from collections import Counter
from threading import Barrier, BrokenBarrierError

URL = 'http://localhost:8082/api/bookings'
EVENT_ID = 9  
NUM_REQUESTS = 20
barrier = Barrier(NUM_REQUESTS)


def book_event(i):
    payload = {
        'eventId': EVENT_ID,
        'participantName': f'Participant {i}',
        'participantEmail': f'participant{i}@test.it'
    }
    print(f'Participant {i}: waiting at barrier...', flush=True)
    try:
        barrier.wait(timeout=15)
        print(f'Participant {i}: sending request...', flush=True)
        response = requests.post(URL, json=payload, timeout=30)
        print(f'Participant {i}: HTTP {response.status_code}', flush=True)
        if response.status_code != 201:
            print(f'Participant {i}: {response.text}', flush=True)
        return response.status_code
    except (requests.RequestException, BrokenBarrierError) as ex:
        print(f'Participant {i}: ERROR {type(ex).__name__}: {ex}', flush=True)
        return 'ERROR'


if __name__ == '__main__':
    print(f'Starting concurrency test: event {EVENT_ID}, {NUM_REQUESTS} requests', flush=True)
    with ThreadPoolExecutor(max_workers=NUM_REQUESTS) as executor:
        results = list(executor.map(book_event, range(NUM_REQUESTS)))
    print('\nResults:', flush=True)
    print(Counter(results), flush=True)
    try:
        response = requests.get(f'{URL}/event/{EVENT_ID}/count', timeout=10)
        print(f'Final booking count: HTTP {response.status_code} - {response.text}', flush=True)
    except requests.RequestException as ex:
        print(f'Count request failed: {ex}', flush=True)
