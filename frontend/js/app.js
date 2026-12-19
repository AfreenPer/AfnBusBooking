const journeyDate = document.getElementById("journeyDate");

const today = new Date();
const localToday = new Date(
    today.getTime() - today.getTimezoneOffset() * 60000
).toISOString().split("T")[0];

journeyDate.min = localToday;
journeyDate.value = localToday;

// Add seat-selection styling
const seatStyles = document.createElement("style");
seatStyles.textContent = `
.seat-overlay {
    position: fixed;
    inset: 0;
    background: rgba(0,0,0,0.65);
    z-index: 9999;
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 15px;
    overflow-y: auto;
}
.seat-modal {
    background: white;
    width: 100%;
    max-width: 650px;
    max-height: 95vh;
    overflow-y: auto;
    padding: 25px;
    border-radius: 15px;
    color: #26364b;
}
.seat-modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 10px;
}
.seat-close {
    border: none;
    background: none;
    color: #333;
    font-size: 28px;
    cursor: pointer;
}
.seat-legend {
    display: flex;
    justify-content: center;
    gap: 20px;
    flex-wrap: wrap;
    margin: 20px 0;
    font-size: 13px;
}
.legend-item {
    display: flex;
    align-items: center;
    gap: 6px;
}
.legend-box {
    width: 17px;
    height: 17px;
    border-radius: 4px;
    border: 1px solid #aaa;
}
.legend-available { background: white; }
.legend-selected { background: #f36b32; }
.legend-booked { background: #bfc4cc; }
.bus-layout {
    max-width: 340px;
    margin: 20px auto;
    padding: 20px;
    border: 1px solid #ddd;
    border-radius: 14px;
    background: #f8f9fc;
}
.driver-area {
    text-align: right;
    padding-bottom: 15px;
    border-bottom: 2px dashed #ccc;
    margin-bottom: 20px;
    color: #777;
}
.seat-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr) 25px repeat(2, 1fr);
    gap: 12px 8px;
    justify-items: center;
}
.seat {
    width: 48px;
    height: 42px;
    border: 1px solid #9ca3af;
    border-radius: 8px 8px 5px 5px;
    background: white;
    color: #26364b;
    cursor: pointer;
    font-weight: bold;
}
.seat:hover:not(:disabled) {
    border-color: #f36b32;
}
.seat.selected {
    background: #f36b32;
    border-color: #f36b32;
    color: white;
}
.seat.booked {
    background: #bfc4cc;
    border-color: #bfc4cc;
    color: #666;
    cursor: not-allowed;
}
.seat-summary {
    background: #f4f6fa;
    border-radius: 10px;
    padding: 15px;
    margin-top: 20px;
}
.seat-summary p {
    margin: 7px 0;
}
.seat-continue {
    width: 100%;
    padding: 14px;
    margin-top: 15px;
    border: none;
    border-radius: 7px;
    background: #f36b32;
    color: white;
    font-size: 16px;
    font-weight: bold;
    cursor: pointer;
}
.seat-continue:disabled {
    background: #aaa;
    cursor: not-allowed;
}
@media(max-width: 480px) {
    .seat-modal { padding: 15px; }
    .seat { width: 39px; height: 38px; font-size: 12px; }
    .bus-layout { padding: 12px; }
}
`;
document.head.appendChild(seatStyles);


// Search buses
async function searchBuses() {

    const source = document.getElementById("source").value;
    const destination = document.getElementById("destination").value;
    const date = journeyDate.value;

    const busList = document.getElementById("busList");
    const message = document.getElementById("message");
    const resultCount = document.getElementById("resultCount");
    const searchBtn = document.getElementById("searchBtn");

    busList.innerHTML = "";

    if (!destination) {
        message.textContent = "Please select a destination.";
        resultCount.textContent = "";
        return;
    }

    if (!date) {
        message.textContent = "Please select your journey date.";
        resultCount.textContent = "";
        return;
    }

    message.textContent = "Searching for available buses...";
    resultCount.textContent = "";
    searchBtn.disabled = true;
    searchBtn.textContent = "SEARCHING...";

    try {

        const response = await fetch(
            `/api/buses/search?source=${encodeURIComponent(source)}&destination=${encodeURIComponent(destination)}&journeyDate=${encodeURIComponent(date)}`
        );

        if (!response.ok) {
            throw new Error("Unable to fetch buses.");
        }

        const buses = await response.json();

        message.textContent = "";

        if (buses.length === 0) {
            message.textContent = "Sorry! No buses found for this route.";
            resultCount.textContent = "0 buses found";
            return;
        }

        resultCount.textContent = `${buses.length} buses found`;

        buses.forEach(bus => {

            const card = document.createElement("div");
            card.className = "bus-card";

            const details = document.createElement("div");
            const name = document.createElement("h3");
            name.textContent = bus.busName;

            const route = document.createElement("p");
            route.textContent = `${bus.source} → ${bus.destination}`;
            details.append(name, route);

            const departure = document.createElement("div");
            const departureTime = document.createElement("strong");
            departureTime.textContent = bus.departureTime;

            const departureLabel = document.createElement("p");
            departureLabel.textContent = "Departure";
            departure.append(departureTime, departureLabel);

            const arrival = document.createElement("div");
            const arrivalTime = document.createElement("strong");
            arrivalTime.textContent = bus.arrivalTime;

            const arrivalLabel = document.createElement("p");
            arrivalLabel.textContent = "Arrival";
            arrival.append(arrivalTime, arrivalLabel);

            const fare = document.createElement("div");
            const fareAmount = document.createElement("strong");
            fareAmount.className = "fare";
            fareAmount.textContent = `₹${bus.fare}`;

            const seats = document.createElement("p");
            seats.textContent = `${bus.availableSeats} seats available`;
            fare.append(fareAmount, seats);

            const button = document.createElement("button");
            button.textContent = "View Seats";

            button.addEventListener("click", () => {
                openSeatSelection(bus, date);
            });

            card.append(details, departure, arrival, fare, button);
            busList.appendChild(card);
        });

    } catch (error) {

        message.textContent = "Unable to connect to the server. Please try again.";
        console.error(error);

    } finally {

        searchBtn.disabled = false;
        searchBtn.textContent = "SEARCH BUSES";
    }
}


// Open seat selection
async function openSeatSelection(bus, date) {

    // Remove an existing seat window, if present
    document.querySelector(".seat-overlay")?.remove();

    const totalSeats = bus.totalSeats;

    // Fetch actual booked seats from the database
    let bookedSeats;

    try {
        const response = await fetch(
            `/api/buses/${encodeURIComponent(bus.busId)}/booked-seats?journeyDate=${encodeURIComponent(date)}`
        );

        if (!response.ok) {
            throw new Error("Unable to load booked seats.");
        }

        bookedSeats = new Set(
            (await response.json()).map(Number)
        );

    } catch (error) {
        console.error("Seat availability error:", error);
        alert("Unable to load seat availability. Please try again.");
        return;
    }

    const overlay = document.createElement("div");
    overlay.className = "seat-overlay";

    const modal = document.createElement("div");
    modal.className = "seat-modal";

    const header = document.createElement("div");
    header.className = "seat-modal-header";

    const heading = document.createElement("h2");
    heading.textContent = "Choose Your Seats";

    const close = document.createElement("button");
    close.className = "seat-close";
    close.textContent = "×";
    close.setAttribute("aria-label", "Close seat selection");

    close.addEventListener("click", () => overlay.remove());

    header.append(heading, close);

    const busInfo = document.createElement("p");
    busInfo.textContent =
        `${bus.busName} | ${bus.source} → ${bus.destination}`;

    const dateInfo = document.createElement("p");
    dateInfo.textContent = `Journey date: ${date}`;

    const legend = document.createElement("div");
    legend.className = "seat-legend";
    legend.innerHTML = `
        <span class="legend-item">
            <span class="legend-box legend-available"></span> Available
        </span>
        <span class="legend-item">
            <span class="legend-box legend-selected"></span> Selected
        </span>
        <span class="legend-item">
            <span class="legend-box legend-booked"></span> Booked
        </span>
    `;

    const layout = document.createElement("div");
    layout.className = "bus-layout";

    const driver = document.createElement("div");
    driver.className = "driver-area";
    driver.textContent = "🚍 Driver";

    const grid = document.createElement("div");
    grid.className = "seat-grid";

    const selectedSeats = new Set();

    const summary = document.createElement("div");
    summary.className = "seat-summary";

    const selectedText = document.createElement("p");
    const totalText = document.createElement("p");

    const continueButton = document.createElement("button");
    continueButton.className = "seat-continue";
    continueButton.textContent = "Continue";
    continueButton.disabled = true;

    function updateSummary() {

        const seats = [...selectedSeats];

        selectedText.textContent = seats.length
            ? `Selected seats: ${seats.map(n => "S" + n).join(", ")}`
            : "Selected seats: None";

        totalText.textContent =
            `Total fare: ₹${seats.length * bus.fare}`;

        continueButton.disabled = seats.length === 0;
    }

    // Create 40 sample seats
    for (let i = 1; i <= totalSeats; i++) {

        // Leave a gap in the middle for the aisle
        if (i % 4 === 3) {
            const aisle = document.createElement("span");
            grid.appendChild(aisle);
        }

        const seat = document.createElement("button");
        seat.className = "seat";
        seat.textContent = `S${i}`;
        seat.type = "button";

        if (bookedSeats.has(i)) {

            seat.classList.add("booked");
            seat.disabled = true;
            seat.title = "Already booked";

        } else {

            seat.title = "Available";

            seat.addEventListener("click", () => {

                if (selectedSeats.has(i)) {

                    selectedSeats.delete(i);
                    seat.classList.remove("selected");

                } else {

                    if (selectedSeats.size >= 6) {
                        alert("You can select a maximum of 6 seats.");
                        return;
                    }

                    selectedSeats.add(i);
                    seat.classList.add("selected");
                }

                updateSummary();
            });
        }

        grid.appendChild(seat);
    }

    layout.append(driver, grid);

    summary.append(selectedText, totalText, continueButton);

    modal.append(header, busInfo, dateInfo, legend, layout, summary);
    overlay.appendChild(modal);
    document.body.appendChild(overlay);

    updateSummary();

    overlay.addEventListener("click", event => {
        if (event.target === overlay) {
            overlay.remove();
        }
    });

    continueButton.addEventListener("click", () => {
        const seats = [...selectedSeats].sort((a, b) => a - b);
        showPassengerDetails(bus, date, seats, overlay);
    });
}
EOF


// Passenger details and database-backed booking confirmation
function showPassengerDetails(bus, date, seats, overlay) {
    const modal = overlay.querySelector(".seat-modal");
    modal.innerHTML = "";

    const style = document.createElement("style");
    style.textContent = `
        .passenger-form { display: grid; gap: 15px; }
        .passenger-card { border: 1px solid #ddd; padding: 15px; border-radius: 10px; }
        .passenger-card label { display: block; margin: 10px 0 5px; font-weight: 600; }
        .passenger-card input, .passenger-card select {
            width: 100%; padding: 10px; border: 1px solid #ccc;
            border-radius: 6px; box-sizing: border-box;
        }
        .booking-button { padding: 12px 20px; background: #176b45;
            color: white; border: 0; border-radius: 7px; cursor: pointer; }
    `;
    modal.appendChild(style);

    const heading = document.createElement("h2");
    heading.textContent = "Passenger Details";

    const info = document.createElement("p");
    info.textContent = `${bus.busName} | ${bus.source} to ${bus.destination} | ${date}`;

    const seatInfo = document.createElement("p");
    seatInfo.textContent = `Seats: ${seats.map(n => "S" + n).join(", ")}`;

    const fare = document.createElement("h3");
    fare.textContent = `Total fare: ₹${seats.length * bus.fare}`;

    const form = document.createElement("form");
    form.className = "passenger-form";

    seats.forEach((seat, index) => {
        const card = document.createElement("div");
        card.className = "passenger-card";

        const title = document.createElement("h3");
        title.textContent = `Passenger ${index + 1} - Seat S${seat}`;

        const nameLabel = document.createElement("label");
        nameLabel.textContent = "Full name";

        const name = document.createElement("input");
        name.type = "text";
        name.name = `name_${index}`;
        name.required = true;
        name.maxLength = 80;

        const ageLabel = document.createElement("label");
        ageLabel.textContent = "Age";

        const age = document.createElement("input");
        age.type = "number";
        age.name = `age_${index}`;
        age.min = "1";
        age.max = "100";
        age.required = true;

        const genderLabel = document.createElement("label");
        genderLabel.textContent = "Gender";

        const gender = document.createElement("select");
        gender.name = `gender_${index}`;
        gender.required = true;
        gender.innerHTML = `
            <option value="">Select gender</option>
            <option value="Male">Male</option>
            <option value="Female">Female</option>
            <option value="Other">Other</option>
        `;

        card.append(title, nameLabel, name, ageLabel, age,
                    genderLabel, gender);
        form.appendChild(card);
    });

    const submit = document.createElement("button");
    submit.type = "submit";
    submit.className = "booking-button";
    submit.textContent = "Confirm Booking";

    form.appendChild(submit);
    modal.append(heading, info, seatInfo, fare, form);

    form.addEventListener("submit", async event => {
        event.preventDefault();

        const passengers = seats.map((seat, index) => ({
            seatNumber: seat,
            name: form.elements[`name_${index}`].value.trim(),
            age: Number(form.elements[`age_${index}`].value),
            gender: form.elements[`gender_${index}`].value
        }));

        if (passengers.some(p =>
            !p.name || !Number.isInteger(p.age) ||
            p.age < 1 || p.age > 100 || !p.gender
        )) {
            alert("Please enter valid details for every passenger.");
            return;
        }

        const requestData = {
            busId: bus.busId,
            journeyDate: date,
            passengers: passengers
        };

        submit.disabled = true;
        submit.textContent = "Saving Booking...";

        try {
            const response = await fetch("/api/bookings", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(requestData)
            });

            const result = await response.json();

            if (!response.ok) {
                throw new Error(
                    result.message || "Booking could not be completed."
                );
            }

            modal.innerHTML = "";

            const success = document.createElement("h2");
            success.textContent = "Booking Confirmed!";

            const message = document.createElement("p");
            message.textContent =
                "Your booking has been successfully saved.";

            const booking = document.createElement("h3");
            booking.textContent = `Booking ID: ${result.bookingId}`;

            const details = document.createElement("p");
            details.textContent =
                `Bus: ${result.busName} | Route: ${result.source} to ${result.destination} | Date: ${result.journeyDate}`;

            const seatDetails = document.createElement("p");
            seatDetails.textContent =
                `Seats: ${result.seats.map(n => "S" + n).join(", ")}`;

            const passengerDetails = document.createElement("div");

            passengers.forEach(p => {
                const line = document.createElement("p");
                line.textContent =
                    `${p.name}, Age ${p.age}, ${p.gender}, Seat S${p.seatNumber}`;
                passengerDetails.appendChild(line);
            });

            const total = document.createElement("h3");
            total.textContent = `Total fare: ₹${result.totalFare}`;

            const status = document.createElement("p");
            status.textContent = `Status: ${result.status}`;

            const close = document.createElement("button");
            close.className = "booking-button";
            close.textContent = "Close";
            close.addEventListener("click", () => overlay.remove());

            modal.append(
                success, message, booking, details,
                seatDetails, passengerDetails, total, status, close
            );

        } catch (error) {
            alert(error.message);
            submit.disabled = false;
            submit.textContent = "Confirm Booking";
        }
    });
}
