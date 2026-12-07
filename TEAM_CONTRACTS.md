# HotelHub – Team Contracts

## 1. Team Members

- Member 1: Rooms and Booking Management
- Member 2: Pricing, Payment and Data Management
- Member 3: Notifications, Housekeeping, Commands and UI

## 2. Package Structure

All Java classes will be under:

`com.hotelhub`

Packages:
- model
- model.room
- model.booking.state
- exception
- repository
- service
- pricing
- payment
- notification
- housekeeping
- report
- command
- ui

## 3. Naming Rules

- Package names: lowercase.
- Class names: PascalCase.
- Method names: camelCase.
- Constants: UPPER_SNAKE_CASE.
- Each public class must be in its own Java file.

## 4. Shared Interfaces and Methods

- `Room.calculateRoomCharge(int nights)` returns `Money`.
- `BookingRepository` handles booking storage.
- `AvailabilityService.isAvailable(Room room, DateRange range)` checks room availability.
- `PricingService.calculateTotal(Booking booking)` calculates the final price.
- `PaymentService.pay(Booking booking)` handles payment.
- `BookingEventPublisher.publish(BookingEvent event)` publishes booking events.

## 5. Collaboration Rules

- Each member works on their assigned branch.
- Do not change shared class or method names without team agreement.
- Communicate before editing another member's files.
- Pull the latest changes before starting new work.
- Test code before creating a Pull Request.
- Keep UML diagrams synchronized with the code.

## 6. Integration

All members must follow the same package structure and shared method signatures to ensure successful integration.
