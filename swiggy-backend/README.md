## Development Test Accounts

These accounts are for local development only.

### Admin
- Email: admin@swiggy.local
- Password: ADMIN_SEED_PASSWORD

### Restaurant Owners
- owner1@swiggy.local
- owner2@swiggy.local
- owner3@swiggy.local
- owner4@swiggy.local
- Password: OWNER_SEED_PASSWORD

### Delivery Partners
- partner1@swiggy.local
- partner2@swiggy.local
- Password: PARTNER_SEED_PASSWORD

### Customers
- 9000000007
- 9000000008
- 9000000009

Customers use OTP-based authentication.

### Running Seed Data

### JWT_SECRET must be a Base64 string
generate one with openssl rand -base64 32.


Activate the dev Spring profile and configure
the required environment variables.