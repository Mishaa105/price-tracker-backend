import http from 'k6/http';
import {check, sleep} from 'k6';

const BASE_URL = 'http://localhost:8080/api/v1';

export const options = {
    scenarios: {
        load_test: {
            executor: 'constant-arrival-rate',
            rate: Number(__ENV.RATE || 1),
            timeUnit: '1s',
            duration: '1m',
            preAllocatedVUs: 300,
            maxVUs: 400
        }
    },
    thresholds: {
        http_req_failed: ['rate<0.01'],
        checks: ['rate>0.99'],
        dropped_iterations: ['count==0']
    }
};

export default function () {
    const homepage = http.get(`${BASE_URL}/homepage`);

    const homepageOk = check(homepage, {
        'homepage: status 200': r => r.status === 200
    });

    if (!homepageOk) {
        sleep(1);
        return;
    }

    const products = homepage.json();

    sleep(1);

    const rates = http.get(`${BASE_URL}/currencies/rates`);

    check(rates, {
        'rates: status 200': r => r.status === 200
    });

    // const search = http.get(`${BASE_URL}/products/search?query=resident`);
    //
    // check(search, {
    //     'search: status 200': r => r.status === 200
    // });

    sleep(1);

    if (products.length > 0) {
        const product = products[
            Math.floor(Math.random() * products.length)
            ];

        const page = http.get(
            `${BASE_URL}/products/page?productId=${encodeURIComponent(product.productId)}`,
            {tags: {name: 'GET /products/page'}}
        );

        check(page, {
            'product page: status 200': r => r.status === 200
        });
    }

    sleep(2);
}