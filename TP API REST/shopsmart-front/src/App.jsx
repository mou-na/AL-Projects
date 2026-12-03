import { useEffect, useState } from "react";
import "./App.css";

const API_URL = import.meta.env.VITE_API_URL;

function App() {
  const [activeTab, setActiveTab] = useState("clients");
  const [apiStatus, setApiStatus] = useState("checking");

  const [clients, setClients] = useState([]);
  const [produits, setProduits] = useState([]);
  const [commandes, setCommandes] = useState([]);

  const [clientForm, setClientForm] = useState({
    nom: "",
    prenom: "",
    email: "",
    telephone: "",
  });

  const [commandeForm, setCommandeForm] = useState({
    clientId: "",
    produitId: "",
    quantite: 1,
  });

  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function apiRequest(endpoint, options = {}) {
    const response = await fetch(`${API_URL}${endpoint}`, {
      ...options,
      headers: {
        "Content-Type": "application/json",
        ...options.headers,
      },
    });

    if (!response.ok) {
      let errorMessage = `Erreur HTTP ${response.status}`;

      try {
        const data = await response.json();
        errorMessage = data.message || errorMessage;

        if (data.details?.length) {
          errorMessage += " : " + data.details.join(", ");
        }
      } catch {
        // Keep the HTTP error message.
      }

      throw new Error(errorMessage);
    }

    if (response.status === 204) return null;

    return response.json();
  }

  async function loadData() {
    try {
      const [clientsData, produitsData, commandesData] = await Promise.all([
        apiRequest("/clients"),
        apiRequest("/produits"),
        apiRequest("/commandes"),
      ]);

      setClients(clientsData);
      setProduits(produitsData);
      setCommandes(commandesData);
      setApiStatus("ok");
    } catch (err) {
      setApiStatus("error");
      setError(err.message);
    }
  }

  useEffect(() => {
    loadData();
  }, []);

  async function addClient(e) {
    e.preventDefault();
    setMessage("");
    setError("");

    try {
      await apiRequest("/clients", {
        method: "POST",
        body: JSON.stringify(clientForm),
      });

      setClientForm({
        nom: "",
        prenom: "",
        email: "",
        telephone: "",
      });

      setMessage("Client ajouté avec succès !");
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  async function deleteClient(id) {
    if (!window.confirm("Voulez-vous supprimer ce client ?")) return;

    setMessage("");
    setError("");

    try {
      await apiRequest(`/clients/${id}`, { method: "DELETE" });
      setMessage("Client supprimé avec succès !");
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  async function addCommande(e) {
    e.preventDefault();
    setMessage("");
    setError("");

    try {
      await apiRequest("/commandes", {
        method: "POST",
        body: JSON.stringify({
          clientId: Number(commandeForm.clientId),
          lignes: [
            {
              produitId: Number(commandeForm.produitId),
              quantite: Number(commandeForm.quantite),
            },
          ],
        }),
      });

      setCommandeForm({
        clientId: "",
        produitId: "",
        quantite: 1,
      });

      setMessage("Commande créée avec succès !");
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  const selectedProduct = produits.find(
    (p) => p.id === Number(commandeForm.produitId),
  );

  return (
    <div className="app">
      <header className="header">
        <div className="brand">
          <div className="brand-icon">S</div>
          <div>
            <h1>ShopSmart</h1>
            <p>Gestion de votre boutique</p>
          </div>
        </div>

        <div className={`api-status ${apiStatus}`}>
          <span className="status-dot"></span>
          {apiStatus === "ok"
            ? "API : ok"
            : apiStatus === "checking"
              ? "API : connexion..."
              : "API : erreur"}
        </div>
      </header>

      <main className="container">
        <section className="welcome">
          <div>
            <p className="eyebrow">TABLEAU DE BORD</p>
            <h2>Bienvenue sur ShopSmart</h2>
            <p>Gérez vos clients, vos produits et vos commandes.</p>
          </div>
        </section>

        <section className="stats">
          <div className="stat-card">
            <span>Clients</span>
            <strong>{clients.length}</strong>
          </div>

          <div className="stat-card">
            <span>Produits</span>
            <strong>{produits.length}</strong>
          </div>

          <div className="stat-card">
            <span>Commandes</span>
            <strong>{commandes.length}</strong>
          </div>
        </section>

        <nav className="tabs">
          <button
            className={activeTab === "clients" ? "active" : ""}
            onClick={() => setActiveTab("clients")}
          >
            Clients
          </button>

          <button
            className={activeTab === "produits" ? "active" : ""}
            onClick={() => setActiveTab("produits")}
          >
            Produits
          </button>

          <button
            className={activeTab === "commandes" ? "active" : ""}
            onClick={() => setActiveTab("commandes")}
          >
            Commandes
          </button>
        </nav>

        {message && <div className="alert success">{message}</div>}
        {error && <div className="alert error">{error}</div>}

        {apiStatus === "error" && (
          <button className="secondary-button" onClick={loadData}>
            Réessayer la connexion
          </button>
        )}

        {activeTab === "clients" && (
          <section className="content">
            <div className="section-heading">
              <div>
                <h2>Gestion des clients</h2>
                <p>Consultez et ajoutez vos clients.</p>
              </div>
            </div>

            <form className="form-card" onSubmit={addClient}>
              <h3>Ajouter un client</h3>

              <div className="form-grid">
                <input
                  placeholder="Nom"
                  value={clientForm.nom}
                  onChange={(e) =>
                    setClientForm({ ...clientForm, nom: e.target.value })
                  }
                  required
                />

                <input
                  placeholder="Prénom"
                  value={clientForm.prenom}
                  onChange={(e) =>
                    setClientForm({ ...clientForm, prenom: e.target.value })
                  }
                  required
                />

                <input
                  type="email"
                  placeholder="Adresse email"
                  value={clientForm.email}
                  onChange={(e) =>
                    setClientForm({ ...clientForm, email: e.target.value })
                  }
                  required
                />

                <input
                  placeholder="Téléphone"
                  value={clientForm.telephone}
                  onChange={(e) =>
                    setClientForm({ ...clientForm, telephone: e.target.value })
                  }
                />
              </div>

              <button className="primary-button" type="submit">
                + Ajouter le client
              </button>
            </form>

            <div className="table-card">
              <h3>Liste des clients</h3>

              <div className="table-wrapper">
                <table>
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Nom complet</th>
                      <th>Email</th>
                      <th>Téléphone</th>
                      <th>Action</th>
                    </tr>
                  </thead>

                  <tbody>
                    {clients.map((client) => (
                      <tr key={client.id}>
                        <td>#{client.id}</td>
                        <td>
                          {client.prenom} {client.nom}
                        </td>
                        <td>{client.email}</td>
                        <td>{client.telephone || "—"}</td>
                        <td>
                          <button
                            className="delete-button"
                            onClick={() => deleteClient(client.id)}
                          >
                            Supprimer
                          </button>
                        </td>
                      </tr>
                    ))}

                    {clients.length === 0 && (
                      <tr>
                        <td colSpan="5" className="empty">
                          Aucun client trouvé.
                        </td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </section>
        )}

        {activeTab === "produits" && (
          <section className="content">
            <div className="section-heading">
              <div>
                <h2>Gestion des produits</h2>
                <p>Consultez les produits disponibles et leur stock.</p>
              </div>
            </div>

            <div className="product-grid">
              {produits.map((produit) => (
                <article className="product-card" key={produit.id}>
                  <div className="product-icon">📦</div>
                  <span className="category">
                    {produit.categorie || "Sans catégorie"}
                  </span>
                  <h3>{produit.nom}</h3>
                  <p>{produit.description || "Aucune description"}</p>
                  <div className="product-bottom">
                    <strong>{Number(produit.prix).toFixed(2)} DT</strong>
                    <span
                      className={produit.stock > 0 ? "in-stock" : "out-stock"}
                    >
                      Stock : {produit.stock}
                    </span>
                  </div>
                  <small>Référence : {produit.reference}</small>
                </article>
              ))}

              {produits.length === 0 && (
                <p className="empty">Aucun produit trouvé.</p>
              )}
            </div>
          </section>
        )}

        {activeTab === "commandes" && (
          <section className="content">
            <div className="section-heading">
              <div>
                <h2>Gestion des commandes</h2>
                <p>Créez une commande et consultez les commandes existantes.</p>
              </div>
            </div>

            <form className="form-card" onSubmit={addCommande}>
              <h3>Créer une commande</h3>

              <div className="form-grid">
                <select
                  value={commandeForm.clientId}
                  onChange={(e) =>
                    setCommandeForm({
                      ...commandeForm,
                      clientId: e.target.value,
                    })
                  }
                  required
                >
                  <option value="">Choisir un client</option>
                  {clients.map((client) => (
                    <option key={client.id} value={client.id}>
                      {client.prenom} {client.nom}
                    </option>
                  ))}
                </select>

                <select
                  value={commandeForm.produitId}
                  onChange={(e) =>
                    setCommandeForm({
                      ...commandeForm,
                      produitId: e.target.value,
                    })
                  }
                  required
                >
                  <option value="">Choisir un produit</option>
                  {produits.map((produit) => (
                    <option
                      key={produit.id}
                      value={produit.id}
                      disabled={produit.stock <= 0}
                    >
                      {produit.nom} — {produit.prix} DT (Stock : {produit.stock}
                      )
                    </option>
                  ))}
                </select>

                <input
                  type="number"
                  min="1"
                  max={selectedProduct?.stock}
                  value={commandeForm.quantite}
                  onChange={(e) =>
                    setCommandeForm({
                      ...commandeForm,
                      quantite: e.target.value,
                    })
                  }
                  required
                />
              </div>

              <button
                className="primary-button"
                type="submit"
                disabled={!clients.length || !produits.length}
              >
                + Créer la commande
              </button>
            </form>

            <div className="table-card">
              <h3>Liste des commandes</h3>

              <div className="table-wrapper">
                <table>
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Client</th>
                      <th>Date</th>
                      <th>Statut</th>
                      <th>Total</th>
                    </tr>
                  </thead>

                  <tbody>
                    {commandes.map((commande) => (
                      <tr key={commande.id}>
                        <td>#{commande.id}</td>
                        <td>{commande.clientNom}</td>
                        <td>
                          {commande.dateCommande
                            ? new Date(
                                commande.dateCommande,
                              ).toLocaleDateString()
                            : "—"}
                        </td>
                        <td>
                          <span className="status-badge">
                            {commande.statut}
                          </span>
                        </td>
                        <td>{Number(commande.total).toFixed(2)} DT</td>
                      </tr>
                    ))}

                    {commandes.length === 0 && (
                      <tr>
                        <td colSpan="5" className="empty">
                          Aucune commande trouvée.
                        </td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </section>
        )}
      </main>

      <footer>ShopSmart — Application de gestion de boutique</footer>
    </div>
  );
}

export default App;
