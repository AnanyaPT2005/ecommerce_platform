
<%@ page import="java.util.*" %>

<!DOCTYPE html>
<html>
<head>
<title>My Cart</title>

<style>

body {
    font-family: Arial;
    background-color: #f3f3f3;
    margin: 0;
}

/* HEADER */

.header {
    background-color: #232f3e;
    color: white;
    padding: 15px 30px;
    font-size: 24px;
    font-weight: bold;
    display: flex;
    align-items: center;
    gap: 20px;
}

.back-btn {
    color: white;
    text-decoration: none;
    font-size: 18px;
}

/* CONTAINER */

.container {
    padding: 30px;
}

/* CART ITEM */

.cart-item {
    background-color: white;
    display: flex;
    align-items: center;
    gap: 20px;
    padding: 15px;
    margin-bottom: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.cart-item img {
    width: 120px;
    height: 120px;
    object-fit: cover;
    border-radius: 6px;
}

.info {
    flex: 1;
}

/* QUANTITY BUTTONS */

.qty-box {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-top: 10px;
}

.qty-btn {
    background-color: #232f3e;
    color: white;
    border: none;
    padding: 6px 12px;
    cursor: pointer;
    border-radius: 4px;
}

.remove-btn {
    background-color: crimson;
    color: white;
    border: none;
    padding: 6px 12px;
    cursor: pointer;
    border-radius: 4px;
}

/* TOTAL BOX */

.total-box {
    background-color: white;
    padding: 20px;
    border-radius: 8px;
    margin-top: 20px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.pay-btn {
    background-color: #ffd814;
    border: none;
    padding: 12px 20px;
    cursor: pointer;
    border-radius: 6px;
    font-weight: bold;
    margin-top: 10px;
}

/* PAYMENT MODAL */

.modal {
    display: none;
    position: fixed;
    z-index: 2000;
    left: 0;
    top: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0,0,0,0.5);
}

.modal-content {
    background-color: white;
    width: 400px;
    padding: 30px;
    border-radius: 10px;
    text-align: center;

    position: absolute;
    top: 50%;
    left: 50%;

    transform: translate(-50%, -50%);
}

.close-btn {
    margin-top: 20px;
    background-color: #232f3e;
    color: white;
    border: none;
    padding: 10px 18px;
    cursor: pointer;
    border-radius: 6px;
}

</style>
</head>

<body>

<!-- HEADER -->

<div class="header">

    <a href="products" class="back-btn" style="background-color: tomato; padding: 10px 15px; border-radius: 2px ;">
         Back
    </a>

    My Cart

</div>

<!-- CONTENT -->

<div class="container">

<%
List<Map<String, String>> cartItems =
    (List<Map<String, String>>) request.getAttribute("cartItems");

Double total =
    (Double) request.getAttribute("total");
%>

<% if (cartItems == null || cartItems.isEmpty()) { %>

    <h2>Your cart is empty</h2>

<% } else { %>

    <% for (Map<String, String> item : cartItems) { %>

        <div class="cart-item">

            <img src="<%= item.get("image") %>">

            <div class="info">

                <h2><%= item.get("name") %></h2>

                <p>
                    Price:
                    Rs. <%= item.get("price") %>
                </p>

                <!-- QUANTITY -->

                <div class="qty-box">

                    <!-- DECREASE -->

                    <form action="cart" method="post">

                        <input type="hidden"
                               name="productId"
                               value="<%= item.get("id") %>">

                        <input type="hidden"
                               name="action"
                               value="decrease">

                        <button class="qty-btn"
                                type="submit">
                            -
                        </button>

                    </form>

                    <strong>
                        <%= item.get("qty") %>
                    </strong>

                    <!-- INCREASE -->

                    <form action="cart" method="post">

                        <input type="hidden"
                               name="productId"
                               value="<%= item.get("id") %>">

                        <input type="hidden"
                               name="action"
                               value="increase">

                        <button class="qty-btn"
                                type="submit">
                            +
                        </button>

                    </form>

                    <!-- REMOVE -->

                    <form action="cart" method="post">

                        <input type="hidden"
                               name="productId"
                               value="<%= item.get("id") %>">

                        <input type="hidden"
                               name="action"
                               value="remove">

                        <button class="remove-btn"
                                type="submit">
                            Remove
                        </button>

                    </form>

                </div>

                <p style="margin-top:10px;">

                    Subtotal:
                    Rs. <%= item.get("subtotal") %>

                </p>

            </div>

        </div>

    <% } %>

    <!-- TOTAL -->

    <div class="total-box">

        <h2>Total: Rs. <%= total %></h2>

        <form action="checkout"
      method="post">

    <button class="pay-btn"
            type="submit">

        Proceed to Payment

    </button>

</form>

    </div>

<% } %>

</div>

<!-- PAYMENT MODAL -->

<!-- <div id="paymentModal" class="modal">

    <div class="modal-content">

        <h2>Payment Successful 🎉</h2>

        <p id="deliveryDateText"></p>

        <button class="close-btn"
                onclick="closeModal()">

            OK

        </button>

    </div>

</div> -->

<!-- SCRIPT -->

<script>

// function showPaymentSuccess() {

//     let date = new Date();

//     date.setDate(date.getDate() + 3);

//     let deliveryDate =
//         date.toDateString();

//     document.getElementById(
//         "deliveryDateText"
//     ).innerHTML =
//         "Your order will arrive on <br><br><strong>"
//         + deliveryDate +
//         "</strong>";

//     document.getElementById(
//         "paymentModal"
//     ).style.display = "block";
// }

// function closeModal() {

//     window.location.href =
//         "cart?action=clear";
// }

</script>

</body>
</html>