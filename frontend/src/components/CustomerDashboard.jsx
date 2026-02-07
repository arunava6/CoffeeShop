import React, { useState, useEffect } from 'react';
import api from '../api/axios';

const CustomerDashboard = () => {
    const [cart, setCart] = useState({});
    const [activeOrders, setActiveOrders] = useState([]);
    const [menu, setMenu] = useState([]);
    const [loading, setLoading] = useState(false);

    useEffect(() => {
        fetchMenu();
        fetchOrders();
        const interval = setInterval(fetchOrders, 5000);
        return () => clearInterval(interval);
    }, []);

    const fetchMenu = async () => {
        try {
            const res = await api.get('/menu');
            setMenu(res.data);
        } catch (err) {
            console.error("Failed to fetch menu", err);
        }
    };

    const fetchOrders = async () => {
        try {
            const res = await api.get('/orders');
            // Filter only active or recent
            setActiveOrders(res.data.reverse());
        } catch (err) {
            console.error(err);
        }
    };

    const addToCart = (type) => {
        setCart(prev => ({ ...prev, [type]: (prev[type] || 0) + 1 }));
    };

    const removeFromCart = (type) => {
        setCart(prev => {
            const newCart = { ...prev };
            if (newCart[type] > 1) newCart[type]--;
            else delete newCart[type];
            return newCart;
        });
    };

    const placeOrder = async () => {
        setLoading(true);
        const items = Object.entries(cart).map(([type, qty]) => ({
            drinkType: type,
            quantity: qty
        }));

        try {
            await api.post('/orders', { items });
            setCart({});
            fetchOrders();
            alert('Order placed successfully!');
        } catch (err) {
            alert('Failed to place order');
        } finally {
            setLoading(false);
        }
    };

    const totalPrice = Object.entries(cart).reduce((sum, [type, qty]) => {
        const drink = menu.find(d => d.name === type);
        return sum + ((drink ? drink.price : 0) * qty);
    }, 0);

    return (
        <div className="grid md:grid-cols-2 gap-8">
            <div className="space-y-6">
                <h2 className="text-2xl font-bold text-coffee-800">Menu</h2>
                <div className="grid gap-4">
                    {menu.map(drink => (
                        <div key={drink.id} className="bg-white p-4 rounded-lg shadow border border-coffee-100 flex justify-between items-center transition hover:shadow-md">
                            <div>
                                <h3 className="font-semibold text-lg">{drink.name}</h3>
                                <p className="text-sm text-coffee-600">₹{drink.price} • {drink.prepTimeMinutes} min</p>
                            </div>
                            <div className="flex items-center gap-3">
                                {cart[drink.name] > 0 && (
                                    <button onClick={() => removeFromCart(drink.name)} className="w-8 h-8 rounded-full bg-coffee-200 hover:bg-coffee-300 flex items-center justify-center">-</button>
                                )}
                                <span className={cart[drink.name] ? 'font-bold' : 'hidden'}>{cart[drink.name]}</span>
                                <button onClick={() => addToCart(drink.name)} className="w-8 h-8 rounded-full bg-coffee-600 text-white hover:bg-coffee-700 flex items-center justify-center">+</button>
                            </div>
                        </div>
                    ))}
                </div>

                {Object.keys(cart).length > 0 && (
                    <div className="card sticky bottom-4">
                        <div className="flex justify-between items-center mb-4">
                            <span className="font-bold text-xl">Total: ₹{totalPrice}</span>
                            <button onClick={placeOrder} disabled={loading} className="btn-primary">
                                {loading ? 'Placing Order...' : 'Place Order'}
                            </button>
                        </div>
                    </div>
                )}
            </div>

            <div className="space-y-6">
                <h2 className="text-2xl font-bold text-coffee-800">My Orders</h2>
                <div className="space-y-4">
                    {activeOrders.length === 0 ? (
                        <p className="text-coffee-600">No recent orders.</p>
                    ) : (
                        activeOrders.map(order => (
                            <div key={order.id} className="card">
                                <div className="flex justify-between mb-2">
                                    <span className="font-bold">Order #{order.id}</span>
                                    <span className={`px-2 py-1 rounded text-xs font-bold ${order.status === 'COMPLETED' ? 'bg-green-100 text-green-800' :
                                        order.status === 'CANCELLED' ? 'bg-red-100 text-red-800' :
                                            'bg-blue-100 text-blue-800'
                                        }`}>
                                        {order.status}
                                    </span>
                                </div>
                                <div className="text-sm text-coffee-700 mb-2">
                                    {order.items.map((item, idx) => {
                                        // item.drinkType is now the Object from ManyToOne? No, serialization likely sends object or just ID/Name?
                                        // Jackson usually serializes the whole object unless @JsonIgnore'd.
                                        // Wait, OrderItem has "DrinkType drinkType". So it will be an object {id, name, ...}
                                        // Let's handle both string (legacy/transition) or object.
                                        const typeName = item.drinkType.name || item.drinkType;
                                        const drinkInfo = menu.find(d => d.name === typeName);
                                        const price = item.price; // Use stored price
                                        return (
                                            <span key={idx}>
                                                {item.quantity}x {typeName} <span className="text-xs text-gray-500">(₹{price})</span>
                                                {idx < order.items.length - 1 ? ', ' : ''}
                                            </span>
                                        );
                                    })}
                                </div>
                                <div className="text-sm font-bold text-coffee-800 mb-1">
                                    Total: ₹{order.totalPrice}
                                </div>
                                <div className="text-xs text-gray-500">
                                    Placed: {new Date(order.orderTime).toLocaleTimeString()}
                                    {order.assignedBarista && (
                                        <span className="block mt-1 text-coffee-600">
                                            Barista: {order.assignedBarista.name}
                                        </span>
                                    )}
                                </div>
                            </div>
                        ))
                    )}
                </div>
            </div>
        </div>
    );
};

export default CustomerDashboard;
