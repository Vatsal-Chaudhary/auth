import { useContext, useEffect, useState } from "react"
import { AuthContext } from "react-oauth2-code-pkce"

function App() {
  const { token, tokenData, logIn, logOut, isAuthenticated } = useContext(AuthContext);
  const [message, setMessage] = useState("");

  useEffect(() => {
    if (token) {
      console.log("Access Token:", token);
      fetchHome();
    }
  }, [token])

  const fetchHome = async () => {
    try {
      const response = await fetch("http://localhost:8080/api/home", {
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'text/plain; charset=utf-8'
        }
      });

      if (response.ok) {
        const text = await response.text();
        setMessage(text);
      }
    } catch (error) {
      console.warn("Error fetching protected resource:", error);
      setMessage("Error fetching protected resource");
    }
  }

  return (
    <div style={{ padding: '2rem' }}>
      <h1>Welcome to the PKCE Demo</h1>
      <div>
        {!token ? (
          <button onClick={() => logIn()}>Login</button>
        ) : (
          <>
            <button onClick={() => logOut()}>Logout</button>
            <div>
              <h3>Message from API</h3>
              <p>{message}</p>
              <h3>Token Data: </h3>
              <pre>{JSON.stringify(tokenData, null, 2)}</pre>
            </div>
          </>
        )}
      </div>
    </div>
  )
}

export default App
