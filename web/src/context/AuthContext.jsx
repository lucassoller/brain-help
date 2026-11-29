import { createContext, useContext, useState } from "react";

const AuthContext = createContext();

export function AuthProvider({ children }) {
    const [medico, setMedico] = useState(() => {
        const medicoStorage = localStorage.getItem("@brainhelp:medico");
        return medicoStorage ? JSON.parse(medicoStorage) : null;
    });

    function login(medicoLogado, token) {
        localStorage.setItem("@brainhelp:token", token);
        localStorage.setItem("@brainhelp:medico", JSON.stringify(medicoLogado));
        setMedico(medicoLogado);
    }

    function logout() {
        localStorage.removeItem("@brainhelp:token");
        localStorage.removeItem("@brainhelp:medico");
        setMedico(null);
    }

    return (
        <AuthContext.Provider
            value={{
                medico,
                setMedico,
                login,
                logout,
            }}
        >
            {children}
        </AuthContext.Provider>
    );
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
    return useContext(AuthContext);
}