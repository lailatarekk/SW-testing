const STORAGE_KEY = "bankAccountsState";

function seedAccounts() {
    return [
        { accountNumber: "ACC-1001", ownerName: "John Doe", balance: 1000, status: "Verified" },
        { accountNumber: "ACC-1002", ownerName: "Sara Ali", balance: 2500, status: "Unverified" },
        { accountNumber: "ACC-1003", ownerName: "Omar Hassan", balance: 500, status: "Suspended" }
    ];
}

function loadAccounts() {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
        try {
            const parsed = JSON.parse(raw);
            if (Array.isArray(parsed)) return parsed;
        } catch (_) {}
    }
    const initial = seedAccounts();
    localStorage.setItem(STORAGE_KEY, JSON.stringify(initial));
    return initial;
}

function saveAccounts(list) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(list));
}