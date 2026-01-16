package BUS;

import DAO.AccountDAO;
import DTO.AccountDTO;
import org.mindrot.jbcrypt.BCrypt;

import java.util.ArrayList;
import java.util.stream.Collectors;

public class AccountBUS {
    private ArrayList<AccountDTO> cachedList;
    private AccountDAO accountDAO = AccountDAO.getInstance();

    public AccountBUS() {
        readData();
    }

    public void readData() {
        if (cachedList == null) {
            cachedList = new ArrayList<>();
        }
        cachedList = accountDAO.selectAll();
    }
    
    // LOGIN
    public String checkLogin(String user, String passInput) {
        if (cachedList == null) readData();

        for (AccountDTO accountInList : cachedList) {
            if (accountInList.getUsername().equals(user)) {
                if (accountInList.getStatus() == 0) {
                    return "Account Locked";
                }
                boolean isMatch = false;
                try {
                    isMatch = BCrypt.checkpw(passInput, accountInList.getPassword());
                } catch (IllegalArgumentException e) {
                    if(accountInList.getPassword().equals(passInput)) isMatch = true;
                }
                if (isMatch) {
                    return "SUCCESS";
                } else {
                    return "Wrong Password";
                }
            }
        }
        return "User not found";
    }

    public AccountDTO getAccount(String user) {
        for (AccountDTO accountInList : cachedList) {
            if (accountInList.getUsername().equals(user)) {
                return accountInList;
            }
        }
        return null;
    }

    // ADD ACCOUNT
    public String addAccount(AccountDTO newAccountCandidate) {
        for (AccountDTO existingAccount : cachedList) {
            if (existingAccount.getUsername().equalsIgnoreCase(newAccountCandidate.getUsername())) {
                return "Username already exists!";
            }
        }
        String salt = BCrypt.gensalt(12);
        String hashedPassword = BCrypt.hashpw(newAccountCandidate.getPassword(), salt);
        newAccountCandidate.setPassword(hashedPassword);

        if (accountDAO.insert(newAccountCandidate) > 0) {
            readData();
            return "SUCCESS";
        }
        return "Database Error";
    }

    // UPDATE ACCOUNT
    public String updateAccount(AccountDTO updatedVersion) {

        AccountDTO oldAccount = getAccount(updatedVersion.getUsername());
        if (oldAccount != null) {
            if (!updatedVersion.getPassword().equals(oldAccount.getPassword())) {
                String salt = BCrypt.gensalt(12);
                String hashedPassword = BCrypt.hashpw(updatedVersion.getPassword(), salt);
                updatedVersion.setPassword(hashedPassword);
            }
        }

        if (accountDAO.update(updatedVersion) > 0) {
            for (int i = 0; i < cachedList.size(); i++) {
                if (cachedList.get(i).getId() == updatedVersion.getId()) {
                    cachedList.set(i, updatedVersion);
                    break;
                }
            }
            return "SUCCESS";
        }
        return "Update Failed";
    }

    // DELETE ACCOUNT
    public String deleteAccount(int idToDelete, int currentUserId) {
        if (idToDelete == currentUserId) return "Cannot delete your own account while logged in!";
        int adminCount = 0;
        for (AccountDTO adminChecker : cachedList) {
            if (adminChecker.getRole().equalsIgnoreCase("admin")) adminCount++;
        }
        AccountDTO accountToDelete = null;
        for(AccountDTO accountInList : cachedList) {
            if(accountInList.getId() == idToDelete) {
                accountToDelete = accountInList;
                break;
            }
        }
        if (accountToDelete != null && accountToDelete.getRole().equalsIgnoreCase("admin") && adminCount <= 1) {
            return "Cannot delete the only remaining Admin!";
        }
        if (accountDAO.delete(idToDelete) > 0) {
            cachedList.removeIf(user -> user.getId() == idToDelete);
            return "SUCCESS";
        }
        return "Delete Failed";
    }

    // SEARCH ACCOUNT
    public ArrayList<AccountDTO> searchAccount(String keyword) {
        if (cachedList == null) readData();
        if (keyword == null || keyword.trim().isEmpty()) return cachedList;

        String lowerKey = keyword.toLowerCase();
        return cachedList.stream()
                .filter(acc -> acc.getUsername().toLowerCase().contains(lowerKey) ||
                        acc.getFull_name().toLowerCase().contains(lowerKey))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<AccountDTO> getList() {
        if(cachedList == null) readData();
        return cachedList;
    }
}