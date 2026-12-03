async function login() {

    const username =
        document.getElementById("username").value;

    const password =
        document.getElementById("password").value;

    try {

        const response =
            await fetch(
                "http://localhost:8080/login",
                {
                    method: "POST",

                    headers: {
                        "Content-Type":
                            "application/json"
                    },

                    body: JSON.stringify({
                        username,
                        password
                    })
                }
            );

        const data =
            await response.json();

        console.log(data);

        document.getElementById(
            "message"
        ).textContent =
            JSON.stringify(
                data,
                null,
                2
            );

    } catch (error) {

        console.error(error);

        document.getElementById(
            "message"
        ).textContent =
            error;
    }
}