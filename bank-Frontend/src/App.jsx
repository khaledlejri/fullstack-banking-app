import React, { useEffect, useState } from 'react';
import { getAccounts, createAccount, deposit, withdraw, transfer, getTransfers } from './services/api';

function App() {
    const [accounts, setAccounts] = useState([]);
    const [loading, setLoading] = useState(false);
    const [name, setName] = useState('');
    const [initial, setInitial] = useState('');
    const [message, setMessage] = useState('');

    useEffect(() => { load(); }, []);

    const load = async () => {
        setLoading(true);
        try {
            const res = await getAccounts();
            setAccounts(res.data);
        } catch (e) {
            console.error(e);
            setMessage('Failed to load accounts');
        } finally { setLoading(false); }
    };

    const handleCreate = async (e) => {
        e.preventDefault();
        try {
            await createAccount({ accountName: name, initialBalance: initial ? Number(initial) : 0 });
            setMessage('Account created');
            setName(''); setInitial('');
            load();
        } catch (err) {
            setMessage(err?.response?.data?.message || 'Create failed');
        }
    };

    return (
        <div className="max-w-4xl mx-auto p-6">
            <h1 className="text-2xl font-bold mb-6">Fast & Reckless Bank</h1>
            
            {/* Create Account */}
            <div className="bg-white border rounded p-4 mb-6">
                <h2 className="font-semibold mb-3">Create Account</h2>
                <form onSubmit={handleCreate} className="flex gap-3">
                    <input 
                        placeholder="Account name" 
                        value={name} 
                        onChange={e => setName(e.target.value)} 
                        required 
                        className="flex-1 px-3 py-2 border rounded"
                    />
                    <input 
                        placeholder="Initial balance" 
                        value={initial} 
                        onChange={e => setInitial(e.target.value)} 
                        type="number" 
                        step="0.01" 
                        className="w-32 px-3 py-2 border rounded"
                    />
                    <button type="submit" className="px-4 py-2 bg-gray-800 text-white rounded">
                        Create
                    </button>
                </form>
            </div>

            {/* Message */}
            {message && (
                <div className={`p-3 rounded mb-4 ${
                    message.includes('failed') || message.includes('Failed') 
                        ? 'bg-red-100 text-red-700' 
                        : 'bg-green-100 text-green-700'
                }`}>
                    {message}
                </div>
            )}

            {/* Refresh */}
            <div className="mb-4">
                <button onClick={load} className="px-3 py-1 border rounded">
                    Refresh
                </button>
                {loading && <span className="ml-2 text-gray-600">Loading...</span>}
            </div>

            {/* Accounts */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {accounts.map(a => (
                    <AccountCard key={a.accountId} account={a} allAccounts={accounts} refresh={load} />
                ))}
            </div>
        </div>
    );
}

function AccountCard({ account, allAccounts, refresh }) {
    const [amt, setAmt] = useState('');
    const [toId, setToId] = useState('');
    const [transfers, setTransfers] = useState([]);
    const [message, setMessage] = useState('');

    const doDeposit = async () => {
        try {
            await deposit(account.accountId, { amount: Number(amt) });
            setMessage('Deposit successful');
            setAmt('');
            refresh();
        } catch (err) {
            setMessage(err?.response?.data?.message || 'Deposit failed');
        }
    };

    const doWithdraw = async () => {
        try {
            await withdraw(account.accountId, { amount: Number(amt) });
            setMessage('Withdraw successful');
            setAmt('');
            refresh();
        } catch (err) {
            setMessage(err?.response?.data?.message || 'Withdraw failed');
        }
    };

    const doTransfer = async () => {
        try {
            await transfer({ fromAccountId: account.accountId, toAccountId: toId, amount: Number(amt) });
            setMessage('Transfer successful');
            setAmt(''); setToId('');
            refresh();
        } catch (err) {
            setMessage(err?.response?.data?.message || 'Transfer failed');
        }
    };

    const loadTransfers = async () => {
        try {
            const res = await getTransfers(account.accountId);
            setTransfers(res.data);
        } catch (err) {
            setMessage('Failed to load transfers');
        }
    };

    const otherAccounts = allAccounts.filter(acc => acc.accountId !== account.accountId);

    return (
        <div className="bg-white border rounded p-4">
            <div className="mb-3">
                <h3 className="font-semibold">{account.accountName}</h3>
                <p className="text-sm text-gray-600">ID: {account.accountId.substring(0, 8)}...</p>
                <p className="text-lg font-bold">${Number(account.balance).toFixed(2)}</p>
            </div>

            {message && (
                <div className={`p-2 rounded mb-3 text-sm ${
                    message.includes('failed') || message.includes('Failed') 
                        ? 'bg-red-100 text-red-700' 
                        : 'bg-green-100 text-green-700'
                }`}>
                    {message}
                </div>
            )}

            <div className="mb-3">
                <input 
                    placeholder="Amount" 
                    value={amt} 
                    onChange={e => setAmt(e.target.value)} 
                    type="number" 
                    step="0.01" 
                    className="w-full px-3 py-2 border rounded mb-2"
                />
                <div className="flex gap-2">
                    <button onClick={doDeposit} className="flex-1 px-3 py-1 bg-gray-600 text-white rounded">
                        Deposit
                    </button>
                    <button onClick={doWithdraw} className="flex-1 px-3 py-1 bg-gray-600 text-white rounded">
                        Withdraw
                    </button>
                </div>
            </div>

            <div className="border-t pt-3">
                <select 
                    value={toId} 
                    onChange={e => setToId(e.target.value)}
                    className="w-full px-3 py-2 border rounded mb-2"
                >
                    <option value="">Select account</option>
                    {otherAccounts.map(acc => (
                        <option key={acc.accountId} value={acc.accountId}>
                            {acc.accountName} (${Number(acc.balance).toFixed(2)})
                        </option>
                    ))}
                </select>
                <button 
                    onClick={doTransfer}
                    disabled={!toId}
                    className="w-full px-3 py-1 bg-gray-600 text-white rounded disabled:bg-gray-400"
                >
                    Transfer
                </button>
            </div>

            <div className="border-t pt-3 mt-3">
                <button onClick={loadTransfers} className="w-full px-3 py-1 border rounded mb-2">
                    Show Transfers
                </button>
                <TransferList transfers={transfers} />
            </div>
        </div>
    );
}

function TransferList({ transfers }) {
    if (!transfers || transfers.length === 0) {
        return <div className="text-gray-500 text-sm">No transfers</div>;
    }

    return (
        <div className="max-h-32 overflow-y-auto">
            <table className="w-full text-xs">
                <thead>
                    <tr className="border-b">
                        <th className="text-left py-1">To</th>
                        <th className="text-left py-1">Amount</th>
                        <th className="text-left py-1">Date</th>
                    </tr>
                </thead>
                <tbody>
                    {transfers.map(t => (
                        <tr key={t.transferId} className="border-b">
                            <td className="py-1">{t.toAccountId.substring(0, 8)}...</td>
                            <td className="py-1">${Number(t.amount).toFixed(2)}</td>
                            <td className="py-1">{new Date(t.timestamp).toLocaleDateString()}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}

export default App;
