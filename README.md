# OnlineFoodApp - Spring Boot Backend

This is your original JDBC + Servlets app converted to a Spring Boot REST backend.
**No frontend included yet** - test everything with Postman first, then we'll wire up
the UI in the next step.

## What changed vs your old app

| Old | New |
|---|---|
| `Servlet` classes (`doGet`/`doPost`) | `@RestController` classes returning JSON |
| Manual `DBConnection.getConnection()` + raw JDBC | `JdbcTemplate` (Spring manages the connection pool via HikariCP) |
| `req.getRequestDispatcher(...).forward(...)` to a JSP | JSON response body |
| Manual `setAutoCommit(false)/commit()/rollback()` | `@Transactional` on the service method |
| `HttpSession` attributes (`user`, `cart`, `cartRestaurantId`, `pendingOrderId`...) | **Same** - session-based login/cart was kept as-is so the migration is low-risk. Postman needs cookies enabled (on by default). |
| `ojdbc8.jar` manually added to `WEB-INF/lib` | `ojdbc8` pulled from Maven Central in `pom.xml` |

Your DB schema, table names, and column names are untouched - point it at the same
Oracle DB you were already using.

## 1. Setup

1. Unzip the project.
2. Open `src/main/resources/application.properties` and check the DB credentials
   match your Oracle setup (currently set to what was in your old `DBConnection.java`):
   ```
   spring.datasource.url=jdbc:oracle:thin:@localhost:1521:xe
   spring.datasource.username=Anand
   spring.datasource.password=12345
   ```
3. Make sure your Oracle DB is running and the tables (`users`, `restaurants`,
   `food_items`, `orders`, `order_items`, `payments`) already exist - this project
   doesn't create them, it assumes they're already there from your old app.

## 2. Run it

**From your IDE (Eclipse/IntelliJ):**
Import as a Maven project, then run `FoodAppApplication.java` as a Java application.

**From the command line** (needs Maven installed):
```
mvn spring-boot:run
```

It starts on **http://localhost:8080**.

## 3. Testing with Postman

Turn on Postman's cookie jar (it's on by default) - login sets a `JSESSIONID`
cookie and every subsequent request needs it, exactly like your old app's session.

### Auth
| Method | URL | Body |
|---|---|---|
| POST | `/api/auth/register` | `{"fullName":"Test User","email":"test@x.com","password":"pass123","phone":"999","address":"Hyderabad"}` |
| POST | `/api/auth/login` | `{"email":"test@x.com","password":"pass123"}` |
| POST | `/api/auth/logout` | - |
| GET | `/api/auth/me` | - (returns current logged-in user) |

To test the admin dashboard, register a user, then in the DB run:
`UPDATE users SET role = 'admin' WHERE email = 'test@x.com';`

### Restaurants (requires login)
| Method | URL |
|---|---|
| GET | `/api/restaurants` |
| GET | `/api/restaurants?search=pizza` |
| GET | `/api/restaurants/{id}` |

### Menu (requires login)
| Method | URL |
|---|---|
| GET | `/api/menu/{restaurantId}` |

### Cart (requires login)
| Method | URL | Body |
|---|---|---|
| GET | `/api/cart` | - |
| POST | `/api/cart/add` | `{"itemId":1,"quantity":2}` |
| POST | `/api/cart/update` | `{"itemId":1,"quantity":3}` (quantity <= 0 removes it) |
| POST | `/api/cart/remove/{itemId}` | - |
| POST | `/api/cart/clear` | - |

### Orders (requires login)
| Method | URL | Body |
|---|---|---|
| POST | `/api/orders` | `{"deliveryAddress":"123 Main St"}` (optional - falls back to your saved address) |
| GET | `/api/orders` | - (your order history) |

Placing an order needs items already in the cart (via `/api/cart/add`).

### Payment (requires login)
| Method | URL | Body |
|---|---|---|
| GET | `/api/payment/pending` | - (shows the order waiting for payment) |
| POST | `/api/payment` | `{"paymentMethod":"cash_on_delivery"}` (or `"card"`, `"upi"` - anything other than `cash_on_delivery` gets a simulated 90% success rate, same as your old servlet) |

### Admin (requires an admin-role user, logged in)
| Method | URL | Body |
|---|---|---|
| GET | `/api/admin/dashboard` | - (users, restaurants, orders, payments, revenue) |
| POST | `/api/admin/orders/status` | `{"orderId":1,"status":"confirmed"}` |
| POST | `/api/admin/restaurants` | `{"name":"Pizza Hub","cuisineType":"Italian","address":"...","phone":"...","imageUrl":"..."}` |
| POST | `/api/admin/restaurants/{id}/delete` | - (soft delete) |
| POST | `/api/admin/restaurants/{id}/restore` | - |
| POST | `/api/admin/food-items` | `{"restaurantId":1,"name":"Margherita","description":"...","price":199.0,"category":"Pizza","imageUrl":"..."}` |
| POST | `/api/admin/food-items/{id}/remove` | - |
| POST | `/api/admin/food-items/{id}/restore` | - |
| GET | `/api/admin/restaurants/{id}/food-items` | - (all items incl. unavailable ones) |

### A typical end-to-end test flow
1. `POST /api/auth/register`
2. `POST /api/auth/login`
3. `GET /api/restaurants` -> grab a `restaurantId`
4. `GET /api/menu/{restaurantId}` -> grab an `itemId`
5. `POST /api/cart/add` with that `itemId`
6. `GET /api/cart` -> confirm it's there
7. `POST /api/orders` -> get back an `orderId`
8. `GET /api/payment/pending` -> confirm it matches
9. `POST /api/payment` -> get payment status
10. `GET /api/orders` -> confirm the order shows up with `status: confirmed`

## 4. Errors

All errors come back as JSON instead of a stack trace or redirect:
```json
{ "success": false, "status": 401, "message": "Please log in first." }
```

## 5. Next step - frontend

Once you've confirmed all of this works in Postman, let me know and we'll build
the frontend (React or plain HTML/JS) that talks to these same endpoints. One
thing to flag now: since the frontend will likely run on a different port
(e.g. `localhost:3000` or `5500`) than the backend (`8080`), we'll need to add a
CORS config + make sure the frontend sends `credentials: 'include'` on fetch
calls so the session cookie gets attached. That's a 5-minute addition when we
get there - not something to worry about yet.
