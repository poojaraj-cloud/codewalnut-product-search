# CodeWalnut Product Search

A product catalog search application with a Spring Boot REST API, MongoDB, and a React + Vite frontend. Users can search active products by name prefix, filter by category, and browse paginated results.

## Technology Stack

- Java 21
- Spring Boot 4.2.1
- Spring Data MongoDB
- MongoDB 8.0 (local verification used MongoDB 8.0.40)
- React 19.3.1
- Vite 8.4.5
- Maven Wrapper and npm

## Architecture

```text
React UI → Vite proxy → Spring Boot REST API → Search Service → MongoDB
```

The search service constructs MongoDB filters, sort order, exact count, and pagination operations. Filtering, sorting, counting, and pagination are executed in MongoDB; the application does not load the full collection to process search results.

## Project Structure

```text
.
├── backend/
│   ├── pom.xml
│   ├── scripts/
│   │   └── seed.js
│   └── src/
│       ├── main/java/com/codewalnut/product_search/
│       │   ├── ProductSearchApplication.java
│       │   ├── config/MongoIndexConfiguration.java
│       │   ├── controller/
│       │   │   ├── ApiExceptionHandler.java
│       │   │   └── SearchController.java
│       │   ├── dto/
│       │   │   ├── ApiErrorResponse.java
│       │   │   ├── ProductResponse.java
│       │   │   └── ProductSearchResponse.java
│       │   ├── model/
│       │   │   ├── Category.java
│       │   │   └── Product.java
│       │   ├── repository/ProductRepository.java
│       │   ├── service/
│       │   │   ├── SearchResult.java
│       │   │   └── SearchService.java
│       │   └── resources/application.properties
│       └── test/java/com/codewalnut/product_search/
│           ├── ProductSearchApplicationTests.java
│           ├── controller/SearchControllerTest.java
│           └── service/SearchServiceTest.java
├── frontend/
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── App.jsx
│       ├── App.css
│       ├── index.css
│       ├── main.jsx
│       ├── components/
│       └── services/productApi.js
└── README.md
```

## Prerequisites

- Java 21
- Node.js and npm compatible with the installed Vite version
- MongoDB 8.0 available at `localhost:27017`
- `mongosh` to run the seed script
- Use the included Maven Wrapper (`backend/mvnw`); a separate Maven installation is not required

If a local MongoDB service is not already running and Docker is available, create a persistent MongoDB 8.0 container with:

```sh
docker run --name product-search-mongo -p 27017:27017 \
  -v product-search-mongo-data:/data/db mongo:8.0
```

For subsequent starts, use `docker start product-search-mongo`.

## Database Setup

The application connects to database `catalog` at `mongodb://localhost:27017/catalog`. The seed script targets the `products` collection and writes seven fixed fixtures plus 50,000 generated products in batches of 1,000.

From the repository root, run:

```sh
mongosh "mongodb://localhost:27017" backend/scripts/seed.js
```

The script upserts the known fixture and generated IDs with their expected document values. It does not delete the collection, drop indexes, or modify documents outside those IDs, so it can be rerun safely.

Verified against the local database:

- Seeded records: 50,007 (7 fixtures and 50,000 generated)
- Active seeded products: 47,064
- Inactive seeded products: 2,943

The seed script prints and checks these counts, duplicate-name fixture records, and the inactive `FIX-004`. To inspect the database in `mongosh`:

```javascript
const catalog = db.getSiblingDB("catalog");
catalog.products.countDocuments({});
catalog.products.countDocuments({ active: true });
catalog.products.countDocuments({ active: false });
catalog.products.getIndexes();
```

## Running the Application

Start the backend from the repository root:

```sh
cd backend
./mvnw spring-boot:run
```

The REST API listens on port `8080`.

In a separate terminal, install frontend dependencies and start Vite:

```sh
cd frontend
npm install
npm run dev
```

The frontend listens on port `5173`. Vite forwards `/api` requests to `http://localhost:8080`. MongoDB must be running and seeded for populated search results.

## API Documentation

### `GET /api/products/search`

| Parameter | Default | Description and validation |
|---|---:|---|
| `q` | empty | Trimmed, case-insensitive literal name prefix; at most 80 characters after trimming. Blank searches all active products. |
| `category` | empty | Optional exact, case-sensitive category: `TOOLS`, `OFFICE`, or `ELECTRONICS`. Whitespace is trimmed. |
| `page` | `0` | Zero-based page index, from 0 through 1000 inclusive. |
| `size` | `20` | Page size, from 1 through 100 inclusive. |

Invalid category, query length, page, size, or nonnumeric pagination values return HTTP 400 with a JSON error body, for example:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid category: tools"
}
```

Example request:

```sh
curl 'http://localhost:8080/api/products/search?q=alpha&category=TOOLS&page=0&size=2'
```

To safely pass a plus sign in a URL, encode it as `%2B`:

```sh
curl 'http://localhost:8080/api/products/search?q=A%2BB'
```

The response contains public product fields only (`id`, `name`, `category`, and `priceCents`) plus pagination metadata:

```json
{
  "items": [
    {
      "id": "FIX-003",
      "name": "Alpha Driver",
      "category": "TOOLS",
      "priceCents": 9000
    },
    {
      "id": "FIX-001",
      "name": "Alpha Drill",
      "category": "TOOLS",
      "priceCents": 10000
    }
  ],
  "page": 0,
  "size": 2,
  "total": 3,
  "totalPages": 2
}
```

## Search Behavior

- Only documents with `active: true` are searchable.
- `q` is trimmed and lowercased using `Locale.ROOT`; prefix matching is literal, with regex metacharacters escaped.
- An optional category is combined with the query as an AND filter.
- Results sort by `nameKey` ascending, then `_id` ascending for deterministic ordering.
- `total` is the exact match count before pagination; `totalPages` is zero when there are no matches.
- Valid pages beyond the final result page return an empty `items` array while retaining the total.
- Maximum page index is 1000; page size is 1–100.

## MongoDB Indexes

The application ensures both named compound indexes on `products` at startup:

- `active_nameKey_id_idx`: `{ active: 1, nameKey: 1, _id: 1 }` — active-only broad and name-prefix searches with result ordering.
- `active_category_nameKey_id_idx`: `{ active: 1, category: 1, nameKey: 1, _id: 1 }` — active-only searches with exact category filtering, prefix matching, and ordering.

## Testing

Backend tests:

```sh
cd backend
./mvnw test
```

Verified result: **19 tests passed**, with no failures or errors. This includes search service validation tests, controller tests using a mocked service, and an application context test; it is not a Mongo-backed automated integration suite.

Frontend production build:

```sh
cd frontend
npm run build
```

Verified result: build succeeds. There is currently no frontend automated test script or test suite.

Manual browser and API scenarios verified include default search, `alpha`, `Alpha Drill`, literal `A+B`, category-only and combined filters, next/previous navigation, page-size changes, empty results, invalid category responses, network failure/retry, request debounce and stale-request cancellation, and a narrow mobile viewport.

## Design Decisions and Limitations

- Authentication, login, and admin functionality are not implemented; they were excluded from the requested scope.
- Backend page indices are capped at 1000. The frontend prevents navigation beyond the reachable page limit and indicates when a larger page size may help.
- No performance benchmark results are claimed.
- Frontend behavior has manual verification but no automated browser test coverage.

## AI Tool Usage

GitHub Copilot Agent Mode was used as an implementation assistant. Source changes, build results, API behavior, and important search edge cases were independently reviewed and verified; generated code was not assumed to be correct without inspection.

## Future Improvements

- Add automated frontend component and browser tests.
- Add production observability for API latency, MongoDB query behavior, and service health.
