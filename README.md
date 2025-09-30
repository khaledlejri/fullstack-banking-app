# Fast & Reckless Bank

A simple banking application built with Spring Boot and React.

## Features

- Create bank accounts
- Deposit money
- Withdraw money  
- Transfer money between accounts
- View transfer history

## Tech Stack

- **Backend**: Spring Boot, Java 17
- **Frontend**: React, Tailwind CSS
- **Storage**: In-memory (no database)

## Quick Start

### Backend
```bash
cd bank-Backend
./mvnw spring-boot:run
```
Backend runs on http://localhost:8080

### Frontend
```bash
cd bank-Frontend
npm install
npm run dev
```
Frontend runs on http://localhost:5173

## API Endpoints

- `GET /api/accounts` - Get all accounts
- `POST /api/accounts` - Create account
- `GET /api/accounts/{id}` - Get account by ID
- `POST /api/accounts/{id}/deposit` - Deposit money
- `POST /api/accounts/{id}/withdraw` - Withdraw money
- `POST /api/accounts/transfer` - Transfer money
- `GET /api/accounts/{id}/transfers` - Get transfer history
