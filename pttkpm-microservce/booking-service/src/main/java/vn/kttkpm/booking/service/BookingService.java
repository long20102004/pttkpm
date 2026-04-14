package vn.kttkpm.booking.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import vn.kttkpm.booking.dao.BookingDAO;
import vn.kttkpm.booking.model.Booking;

import java.time.LocalDate;
import java.util.List;

@Service
public class BookingService {
    private final BookingDAO bookingDAO;

    public BookingService(BookingDAO bookingDAO) {
        this.bookingDAO = bookingDAO;
    }

    public Booking createBooking(int customerId,
                                  int roomId,
                                  LocalDate checkOutDate,
                                  long depositAmount,
                                  long rentPrice) {
        if (depositAmount < 0 || rentPrice < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "depositAmount/rentPrice must be >= 0");
        }
        Booking booking = new Booking(0, customerId, roomId, checkOutDate, depositAmount, rentPrice);
        bookingDAO.create(booking);
        return booking;
    }

    public Booking getBooking(int id) {
        Booking booking = bookingDAO.findById(id);
        if (booking == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found: " + id);
        }
        return booking;
    }

    public Booking checkIn(int bookingId, int contractId, int invoiceId) {
        Booking booking = getBooking(bookingId);
        if (booking.getStatus() == Booking.Status.CHECKED_IN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking already checked in: " + bookingId);
        }
        booking.setContractId(contractId);
        booking.setInvoiceId(invoiceId);
        booking.setStatus(Booking.Status.CHECKED_IN);
        return bookingDAO.updateCheckIn(bookingId, contractId, invoiceId);
    }

    public List<Booking> listByCustomer(int customerId) {
        if (customerId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId must be > 0");
        }
        return bookingDAO.findByCustomerId(customerId);
    }
}
