<!DOCTYPE html>
<html>
<head>
<title>Payment Success</title>

<style>

body {

    font-family: Arial;

    background-color: #f3f3f3;

    display: flex;

    justify-content: center;

    align-items: center;

    height: 100vh;
}

.box {

    background-color: white;

    padding: 40px;

    border-radius: 10px;

    text-align: center;

    box-shadow: 0 2px 10px rgba(0,0,0,0.2);
}

a {

    display: inline-block;

    margin-top: 20px;

    text-decoration: none;

    background-color: #232f3e;

    color: white;

    padding: 12px 20px;

    border-radius: 6px;
}

</style>
</head>

<body>

<div class="box">

    <h1>
        Payment Successful 🎉
    </h1>

    <h2>

        Order ID:
        #<%= request.getAttribute("orderId") %>

    </h2>

    <p>
        Your order has been placed successfully.
    </p>

    <a href="products">

        Continue Shopping

    </a>

</div>

</body>
</html>