# Arrivo — Smart Parcel Management & Delivery Coordination System

Arrivo is a web-based parcel management and delivery coordination platform designed for residential societies, apartment complexes, and gated communities.

The application connects residents with society management through a centralized digital system for parcel registration, tracking, delivery scheduling, and handover management.

Arrivo provides separate interfaces for residents and organization administrators, helping replace manual parcel registers, unorganized notifications, and uncertain parcel collection processes with a structured digital workflow.

## Project Overview

Arrivo simplifies the process of receiving, storing, tracking, and handing over parcels in residential communities.

The platform allows society management to register incoming parcels and associate them with the appropriate resident. Residents can view their parcel details, monitor parcel status, and arrange convenient handover slots.

The system also supports delivery slot availability configuration, capacity management, booking cancellation, rescheduling, and parcel handover confirmation.

### Problem Statement

With the growth of online shopping and courier deliveries, residential communities face several parcel management challenges:

- Increasing volumes of parcels received daily.
- Residents missing parcel notifications.
- Parcels being stored without an organized digital record.
- Manual registers making parcel tracking difficult.
- Confusion regarding parcel ownership and collection.
- Unorganized parcel handover processes.
- Difficulty coordinating collection times between residents and society management.
- Limited visibility into pending and completed parcel deliveries.

### Proposed Solution

Arrivo provides a centralized digital platform that organizes the complete parcel receiving and handover process.

The system enables:

- Digital registration of incoming parcels.
- Resident-specific parcel management.
- Parcel tracking and status updates.
- Delivery handover slot booking.
- Availability and capacity configuration.
- Booking cancellation and rescheduling.
- Digital handover confirmation.
- Centralized parcel and booking records.

## Repository Layout

The project follows a frontend-backend architecture.

```text
Arrivo/
│
├── frontend/
│   ├── src/
│   │   ├── App.jsx
│   │   ├── api.js
│   │   ├── App.css
│   │   └── index.css
│   ├── public/
│   ├── package.json
│   ├── vite.config.js
│   └── index.html
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/arrivo/
│   │   │   │   ├── controller/
│   │   │   │   ├── entity/
│   │   │   │   ├── repository/
│   │   │   │   ├── service/
│   │   │   │   └── ArrivoApplication.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   ├── pom.xml
│   └── mvnw
│
├── README.md
└── .gitignore
```

The frontend provides the user interface and communicates with the Spring Boot backend through REST APIs.

The backend handles business operations, data processing, parcel management, booking management, and database interactions.

## User Roles

Arrivo supports two primary application roles.

### 1. Resident

The resident interface provides access to personal parcels and delivery handover scheduling.

Residents can:

- Access the resident dashboard.
- View incoming parcels.
- Check parcel tracking information.
- Monitor parcel status.
- View parcel details.
- Book parcel handover slots.
- Reschedule existing bookings.
- Cancel delivery bookings.
- View scheduled and previous handovers.
- Track parcel collection progress.

### 2. Organization / Society Management

The organization interface provides parcel and delivery coordination functionality for society administrators or management staff.

Organization users can:

- Access the organization dashboard.
- Register incoming parcels.
- Associate parcels with residents.
- View organization parcel records.
- Manage resident information.
- Update parcel statuses.
- Configure delivery handover availability.
- Set delivery dates and time windows.
- Configure handover capacity.
- View delivery bookings.
- Manage handover schedules.
- Confirm successful parcel handovers.
- Maintain organized parcel records.

## Key Features

### 1. Role-Based User Interfaces

Arrivo provides separate dashboards for residents and organization management.

The application presents relevant parcel information and management functionality according to the selected user role.

The resident portal focuses on personal parcel tracking and collection, while the organization portal focuses on parcel registration, resident coordination, and handover management.

### 2. User Registration and Management

The backend supports user registration and user record management.

Features include:

- User registration.
- Full name and email information.
- Phone number and apartment details.
- Resident and organization user roles.
- Organization association.
- User lookup by ID or email.
- User filtering by role.
- Organization-specific user retrieval.

### 3. Organization Management

The platform supports organization registration and management.

Organization information includes:

- Organization name.
- Organization email.
- Contact phone.
- Organization type.
- Address.
- City and state.
- Pincode.
- Organization status.

Organization records can be retrieved and their status can be updated.

### 4. Parcel Registration

Society management can register incoming parcels in the system.

Parcel information includes:

- Courier company name.
- Sender name.
- Receiver name.
- Receiver phone number.
- Apartment number.
- Building name.
- Parcel description.
- Parcel tracking number.
- Storage location.
- Parcel status.
- Parcel receiving timestamp.

Every parcel is associated with an organization and a resident.

### 5. Parcel Tracking

Arrivo supports parcel tracking through a unique tracking number.

Users and management can retrieve parcel information and monitor its current status.

Tracking functionality includes:

- Tracking number lookup.
- Parcel details retrieval.
- Parcel status monitoring.
- Resident-specific parcel lists.
- Organization-specific parcel lists.
- Status-based parcel filtering.

### 6. Parcel Status Management

The backend supports parcel status updates.

Parcel records include a status field, with the default initial status set to `RECEIVED`.

The application supports updating parcel status through its REST API.

### 7. Delivery Slot Booking

Residents can arrange parcel handover through delivery slot booking.

The booking system supports:

- Parcel-specific handover bookings.
- Resident-specific bookings.
- Organization-specific bookings.
- Delivery date selection.
- Start time and end time selection.
- Optional booking notes.
- Booking status tracking.

Every booking is associated with a parcel, resident, and organization.

### 8. Delivery Availability Management

Organization management can configure handover availability.

Availability configuration includes:

- Delivery date.
- Start time.
- End time.
- Booking capacity.
- Active or inactive availability.

The system supports retrieving availability records for an organization and checking availability for a particular date.

### 9. Booking Rescheduling

Residents can request changes to their existing handover bookings.

The rescheduling functionality supports:

- Updating delivery date.
- Updating start time.
- Updating end time.
- Updating booking notes.
- Associating the request with the resident.

### 10. Booking Cancellation

Arrivo supports cancellation of delivery handover bookings.

The cancellation API accepts a booking ID and an optional resident ID.

Cancelled bookings can be managed through the backend booking lifecycle.

### 11. Parcel Handover Confirmation

The organization management workflow supports confirming parcel handover.

The completion operation records the recipient's name and updates the delivery booking through the backend service.

This provides a digital record of the parcel handover process.

### 12. Parcel and Booking History

The backend supports retrieving parcel and booking records by resident, organization, parcel, date, and status.

These operations provide the foundation for displaying personal parcel history and organization-wide delivery records.

## Technology Stack

### Frontend

| Technology | Purpose |
|---|---|
| React 19 | Component-based user interface |
| Vite | Frontend development server and build tool |
| JavaScript | Application logic |
| Tailwind CSS 4 | Utility-based styling |
| Axios | REST API communication |
| React Router DOM | Frontend routing |
| Lucide React | Interface icons |
| HTML5 | Web structure |
| CSS3 | Styling and responsive layouts |

### Backend

| Technology | Purpose |
|---|---|
| Java | Backend programming language |
| Spring Boot | Backend application framework |
| Spring Web | REST API development |
| Spring Data JPA | Database persistence |
| Hibernate | ORM and entity management |
| Maven | Dependency management and build |
| Maven Wrapper | Consistent Maven execution |

### Database

| Technology | Purpose |
|---|---|
| MySQL | Relational database |
| JPA Entities | Database object mapping |
| Repositories | Database access layer |

## System Architecture

Arrivo follows a layered frontend-backend architecture.

```text
                 ┌────────────────────────────┐
                 │        Arrivo Web          │
                 │       React + Vite         │
                 └──────────────┬─────────────┘
                                │
                                │ HTTP / REST API
                                │ Axios
                                ▼
                 ┌────────────────────────────┐
                 │       Spring Boot          │
                 │       REST Backend         │
                 └──────────────┬─────────────┘
                                │
                  ┌─────────────┼─────────────┐
                  │             │             │
                  ▼             ▼             ▼
           ┌───────────┐ ┌───────────┐ ┌────────────┐
           │   User    │ │  Parcel   │ │ Delivery   │
           │Management │ │Management │ │   Slots    │
           └───────────┘ └───────────┘ └────────────┘
                  │             │             │
                  └─────────────┼─────────────┘
                                │
                                ▼
                 ┌────────────────────────────┐
                 │          MySQL             │
                 │       Database             │
                 └────────────────────────────┘
```

### Application Layers

**Frontend Layer**

Provides resident and organization dashboards, forms, parcel views, tracking interfaces, and booking functionality.

**Controller Layer**

Handles incoming HTTP requests and exposes REST API endpoints.

**Service Layer**

Contains application business logic and coordinates parcel, user, organization, and booking operations.

**Repository Layer**

Handles database persistence and retrieval through Spring Data JPA.

**Database Layer**

Stores application information including users, organizations, parcels, delivery slots, and delivery availability.

## Application Workflow

### Parcel Receiving and Handover Workflow

```text
Courier Parcel Arrives
          |
          ▼
Society Management Receives Parcel
          |
          ▼
Parcel Registered in Arrivo
          |
          ▼
Parcel Linked to Resident
          |
          ▼
Resident Views Parcel
          |
          ▼
Resident Checks Parcel Details
          |
          ▼
Resident Selects Handover Slot
          |
          ▼
Delivery Booking Created
          |
          ▼
Scheduled Parcel Handover
          |
          ▼
Organization Confirms Handover
          |
          ▼
Delivery Record Updated
```

### Resident Workflow

```text
Resident Portal
       |
       ▼
View Dashboard
       |
       ▼
View Incoming Parcels
       |
       ▼
Check Parcel Status
       |
       ▼
Select Parcel
       |
       ▼
Book Delivery Handover Slot
       |
       ▼
View Booking Details
       |
       ▼
Reschedule or Cancel if Needed
       |
       ▼
Collect Parcel
```

### Organization Workflow

```text
Organization Portal
       |
       ▼
Register Incoming Parcel
       |
       ▼
Select Resident
       |
       ▼
Save Parcel Record
       |
       ▼
Manage Parcel Status
       |
       ▼
Configure Handover Availability
       |
       ▼
View Delivery Bookings
       |
       ▼
Coordinate Parcel Collection
       |
       ▼
Confirm Parcel Handover
```

## Database Management

Arrivo uses MySQL as its relational database.

The backend contains JPA entities representing the application's main data structures.

### Main Database Entities

| Entity | Description |
|---|---|
| User | Stores resident and organization user information |
| Organization | Stores society or residential organization details |
| Parcel | Stores incoming parcel and tracking information |
| DeliverySlot | Stores parcel handover bookings |
| DeliverySlotAvailability | Stores configurable handover availability and capacity |

### Entity Relationships

- A user can belong to an organization.
- An organization can manage multiple users.
- An organization can manage multiple parcels.
- A resident can have multiple parcels.
- A parcel is associated with a resident and an organization.
- A parcel can have multiple delivery booking records.
- A delivery booking is associated with a parcel, resident, and organization.
- An organization can configure multiple delivery availability records.

## Backend REST API

The React frontend communicates with the backend through REST APIs.

The default local API base URL is:

`http://localhost:8080/api`

### User APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/users` | Register a user |
| GET | `/users` | Retrieve all users |
| GET | `/users/{id}` | Retrieve user by ID |
| GET | `/users/email/{email}` | Retrieve user by email |
| GET | `/users/role/{role}` | Retrieve users by role |
| GET | `/users/organization/{organizationId}` | Retrieve organization users |

### Organization APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/organizations` | Register organization |
| GET | `/organizations` | Retrieve organizations |
| GET | `/organizations/{id}` | Retrieve organization by ID |
| PATCH | `/organizations/{id}/status` | Update organization status |

### Parcel APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/parcels?organizationId={id}&residentId={id}` | Register parcel |
| GET | `/parcels` | Retrieve all parcels |
| GET | `/parcels/{id}` | Retrieve parcel by ID |
| GET | `/parcels/track/{trackingNumber}` | Track parcel |
| GET | `/parcels/status/{status}` | Retrieve parcels by status |
| GET | `/parcels/resident/{residentId}` | Retrieve resident parcels |
| GET | `/parcels/organization/{organizationId}` | Retrieve organization parcels |
| PATCH | `/parcels/{id}/status?status={status}` | Update parcel status |
| DELETE | `/parcels/{id}` | Delete parcel |

### Delivery Booking APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/delivery-slots/book` | Create parcel handover booking |
| GET | `/delivery-slots` | Retrieve all bookings |
| GET | `/delivery-slots/{id}` | Retrieve booking by ID |
| GET | `/delivery-slots/resident/{residentId}` | Retrieve resident bookings |
| GET | `/delivery-slots/organization/{organizationId}` | Retrieve organization bookings |
| GET | `/delivery-slots/parcel/{parcelId}` | Retrieve parcel bookings |
| GET | `/delivery-slots/date/{date}` | Retrieve bookings by date |
| GET | `/delivery-slots/organization/{organizationId}/date/{date}` | Retrieve organization bookings by date |
| GET | `/delivery-slots/status/{status}` | Retrieve bookings by status |
| PATCH | `/delivery-slots/{id}/status?status={status}` | Update booking status |
| PATCH | `/delivery-slots/{id}/complete?deliveredTo={name}` | Confirm handover completion |
| PATCH | `/delivery-slots/{id}/reschedule` | Reschedule booking |
| PATCH | `/delivery-slots/{id}/cancel?residentId={id}` | Cancel booking |

### Delivery Availability APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/delivery-slots/availability/organization/{organizationId}` | Configure delivery availability |
| GET | `/delivery-slots/availability/organization/{organizationId}` | Retrieve organization availability |
| GET | `/delivery-slots/availability/organization/{organizationId}/date/{date}` | Retrieve availability by date |
| DELETE | `/delivery-slots/availability/organization/{organizationId}/{availabilityId}` | Deactivate availability |

## API Request Examples

### Register a Parcel

```http
POST /api/parcels?organizationId=1&residentId=1
Content-Type: application/json
```

```json
{
  "courierName": "Delhivery",
  "senderName": "Flipkart",
  "receiverName": "Resident Name",
  "receiverPhone": "9876543210",
  "apartmentNumber": "A-101",
  "buildingName": "Tower A",
  "parcelDescription": "Online shopping package",
  "storageLocation": "Reception Shelf 1"
}
```

### Book a Delivery Slot

```http
POST /api/delivery-slots/book
```

Query parameters:

```text
parcelId=1
residentId=1
organizationId=1
deliveryDate=2026-12-10
startTime=10:00:00
endTime=12:00:00
notes=Collect parcel from society reception
```

### Configure Delivery Availability

```http
POST /api/delivery-slots/availability/organization/1
```

Query parameters:

```text
deliveryDate=2026-12-10
startTime=10:00:00
endTime=12:00:00
capacity=10
```

## Local Development

### Prerequisites

- Java Development Kit
- Node.js
- npm
- MySQL Server
- Git
- Visual Studio Code or another IDE

### 1. Clone the Repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
```

Navigate to the project directory:

```bash
cd Arrivo
```

### 2. Configure MySQL

Create the Arrivo database in MySQL:

```sql
CREATE DATABASE arrivo;
```

Configure the backend database connection in:

`backend/src/main/resources/application.properties`

Use the database URL, username, and password configured for your local MySQL installation.

Do not commit real database credentials to GitHub.

### 3. Links
Frontend Deployement - https://arrivo-lac.vercel.app/
Backend Deployement- 

