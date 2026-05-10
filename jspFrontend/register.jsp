<!DOCTYPE html>
<html>
<head>
<title>Register</title>

<style>

body {
    margin: 0;
    font-family: Arial;
    background-color: #f3f3f3;

    display: flex;
    justify-content: center;
    align-items: center;

    height: 100vh;
}

.register-box {

    background-color: white;

    padding: 40px;

    width: 350px;

    border-radius: 10px;

    box-shadow: 0 2px 10px rgba(0,0,0,0.2);
}

h1 {
    text-align: center;
    margin-bottom: 30px;
}

input, select {

    width: 100%;

    padding: 10px;

    margin-bottom: 15px;

    border-radius: 6px;

    border: 1px solid #ccc;
}

button {

    width: 100%;

    background-color: #232f3e;

    color: white;

    border: none;

    padding: 12px;

    border-radius: 6px;

    cursor: pointer;
}

button:hover {
    background-color: #37475a;
}

.link {
    text-align: center;
    margin-top: 15px;
}

a {
    text-decoration: none;
}

</style>
</head>

<body>

<div class="register-box">

    <h1>Register</h1>

    <form action="register" method="post">

        <input type="text"
               name="name"
               placeholder="Full Name"
               required>

        <input type="email"
               name="email"
               placeholder="Email"
               required>

        <input type="password"
               name="password"
               placeholder="Password"
               required>

        <textarea name="address"
                  placeholder="Address"
                  style="
                  width:100%;
                  padding:10px;
                  margin-bottom:15px;
                  border-radius:6px;"></textarea>

        <select name="role"
        id="roleSelect"
        onchange="toggleEmpCode()"
        required>

    <option value="">Select Role</option>

    <option value="user">
        User
    </option>

    <option value="admin">
        Admin
    </option>

</select>

<div id="empCodeSection"
     style="display:none;">

    <input type="text"
           name="empCode"
           placeholder="Employee Code">

</div>
        <button type="submit">

            Register

        </button>

    </form>

    <div class="link">

        Already have an account?

        <a href="login.jsp">
            Login
        </a>

    </div>

</div>
<%
String error =
    (String) request.getAttribute("error");
%>

<% if (error != null) { %>

<div id="popup"
     style="
     position:fixed;
     top:0;
     left:0;
     width:100%;
     height:100%;
     background:rgba(0,0,0,0.5);
     display:flex;
     justify-content:center;
     align-items:center;">

    <div style="
         background:white;
         padding:30px;
         border-radius:10px;
         text-align:center;
         width:300px;">

        <h2 style="color:red;">
            Error
        </h2>

        <p>
            <%= error %>
        </p>

        <button onclick="
                document.getElementById(
                'popup').style.display='none'"
                style="
                background:#232f3e;
                color:white;
                border:none;
                padding:10px 20px;
                border-radius:6px;
                cursor:pointer;">

            OK

        </button>

    </div>

</div>

<% } %>
<script>

function toggleEmpCode() {

    let role =
        document.getElementById(
            "roleSelect"
        ).value;

    let empSection =
        document.getElementById(
            "empCodeSection"
        );

    if (role === "admin") {

        empSection.style.display =
            "block";

    } else {

        empSection.style.display =
            "none";
    }
}

</script>
</body>
</html>