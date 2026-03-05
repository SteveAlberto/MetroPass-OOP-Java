import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.DayOfWeek;

public class metropass {
    public static void main(String[] args) {
        LocalDate today = LocalDate.now();

        System.out.println("Pembuatan tiket");
        WeeklyPass wp = new WeeklyPass("WP1", "Andi", today, today);
        MonthlyPass mp = new MonthlyPass("MP1", "Budi", today, today);
        StudentMonthlyPass smp = new StudentMonthlyPass("SMP1", "Citra", today, today, "12345");
        PayPerRidePass prp = new PayPerRidePass("PRP1", "Deni", today, 500);
        TouristRidePack trp = new TouristRidePack("TRP1", "Eka", today);

        printPassInfo(wp);
        printPassInfo(mp);
        printPassInfo(smp);
        printPassInfo(prp);
        printPassInfo(trp);

        try { prp.ride(); prp.ride(); prp.ride(); } 
        catch (NoRidesLeftException e) { System.out.println("Error Ditangkap: " + e.getMessage()); }

        System.out.println("\nRenew");
        printPassInfo(wp.renew(today.plusDays(1))); 
        printPassInfo(mp.renew(today.plusDays(35))); 
        
        try { for(int i=0; i<10; i++) trp.ride(); } catch(Exception e){} 
        printPassInfo(trp.renew(today.plusDays(1))); 

        System.out.println("Turis Sisa Saldo Kena Denda");
        TouristRidePack trp2 = new TouristRidePack("TRP2", "Fajar", today);
        try { trp2.ride(); } catch(Exception e){} 
        printPassInfo(trp2.renew(today.plusDays(1)));
    }

    public static void printPassInfo(Pass p) {
        System.out.println(p.id + " | " + p.ownerName + " | " + p.getClass().getSimpleName() + " | Harga: " + p.priceInCents());
    }
}
class Pass{
    protected String id;
    protected String ownerName;
    protected LocalDate createdOn;
    protected Integer renewalCount;
    
    protected Pass(String id, String ownerName, LocalDate createdOn) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID tidak boleh kosong");
        }
        if (ownerName == null || ownerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pemilik tidak boleh kosong");
        }

        this.id = id;
        this.ownerName = ownerName;
        this.createdOn = createdOn;
        this.renewalCount = 0;
    } 

    protected long basePriceInCents() {
        return 0;
    }

    protected long discountInCents(long base) {
        return 0;
    }

    protected long penaltyInCents() {
        return 0;
    }

    protected long taxInCents(long subtotal) {
        return 0;
    }

    public final long priceInCents(){
        long base = basePriceInCents();
        long discount = discountInCents(base);
        long penalty = penaltyInCents();
        long subtotal = base - discount + penalty;
        long tax = taxInCents(subtotal);
        long total = subtotal + tax;

        if (total < 0) {
            return 0;
        } else {
            return total;
        }
    }

    public Pass renew (LocalDate renewalDate){
        throw new UnsupportedOperationException("renew not implemented for " + getClass().getSimpleName());
    }
}

    

class TimeBasedPass extends Pass{
    protected LocalDate startDate;
    protected LocalDate endDate;
    protected long renewalPenalty = 0;

    protected TimeBasedPass(String id, String ownerName, LocalDate createdOn, LocalDate startDate) {
        super(id, ownerName, createdOn);
        this.startDate = startDate;
        this.endDate = startDate.plusDays(durationDays());
    }

    @Override
    protected long penaltyInCents() {
        return this.renewalPenalty;
    }

    protected Integer durationDays(){
        return 0;
    }
    
    protected long lateRenewalPenaltyInCents(LocalDate renewalDate){
        return 0;
    }

    public final boolean isActiveOn(LocalDate date){
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }
}

class WeeklyPass extends TimeBasedPass{

    public WeeklyPass (String id, String ownerName, LocalDate createdOn, LocalDate startDate) {
        super(id, ownerName, createdOn, startDate);
    }

    @Override
    protected Integer durationDays() {
        return 7;
    }

    @Override
    protected long basePriceInCents() {
        return 12000 ;
    }

    @Override
    public Pass renew(LocalDate renewalDate) {
        int newRenewalCount = this.renewalCount + 1;
        String newId = this.id + "-R" + newRenewalCount;

        WeeklyPass newPass = new WeeklyPass(newId, this.ownerName, this.createdOn, renewalDate);

        newPass.renewalCount = newRenewalCount;

        return newPass;
    }
}

class MonthlyPass extends TimeBasedPass {

    public MonthlyPass(String id, String ownerName, LocalDate createdOn, LocalDate startDate) {
        super(id, ownerName, createdOn, startDate);
    }

    @Override
    protected Integer durationDays() {
        return 30;
    }

    @Override
    protected long basePriceInCents() {
        return 40000; 
    }

    @Override
    protected long lateRenewalPenaltyInCents(LocalDate renewalDate) {
        if (!renewalDate.isAfter(this.endDate)) {
            return 0;
        }

        long daysLate = ChronoUnit.DAYS.between(this.endDate, renewalDate);

        if (daysLate <= 3) {
            return 0;
        }

        long penalty = daysLate * 500;
        return Math.min(penalty, 10000);
    }

    @Override
    public Pass renew(LocalDate renewalDate) {
        
        int newRenewalCount = this.renewalCount + 1;
        String newId = this.id + "-R" + newRenewalCount;

        MonthlyPass newPass = new MonthlyPass(newId, this.ownerName, this.createdOn, renewalDate);
        
        newPass.renewalCount = newRenewalCount;

        newPass.renewalPenalty = this.lateRenewalPenaltyInCents(renewalDate);
        
        return newPass;
    }
}

class StudentMonthlyPass extends MonthlyPass{
    private String studentId;

    public StudentMonthlyPass(String id, String ownerName, LocalDate createdOn, LocalDate startDate, String studentId) {
        super(id, ownerName, createdOn, startDate);

        if (studentId == null || studentId.isEmpty()) {
            throw new IllegalArgumentException("Student ID tidak boleh kosong");
        }
        this.studentId = studentId;
    }

    @Override protected long discountInCents(long base){
        return (base * 25)/100;
    }

    @Override protected long lateRenewalPenaltyInCents(LocalDate renewalDate){
        if (!renewalDate.isAfter(this.endDate)) {
            return 0;
        }

        long daysLate = ChronoUnit.DAYS.between(this.endDate, renewalDate);

        if (daysLate <= 1) {
            return 0;
        }

        long penalty = daysLate * 800;
        return Math.min(penalty, 12000);
    }

    @Override public Pass renew(LocalDate renewalDate){
        int newRenewalCount = this.renewalCount + 1;
        String newId = this.id + "-R" + newRenewalCount;

        StudentMonthlyPass newPass = new StudentMonthlyPass(newId, this.ownerName, this.createdOn, renewalDate, this.studentId);
        
        newPass.renewalCount = newRenewalCount;
        
        return newPass;
    }
}

class NoRidesLeftException extends Exception {
    public NoRidesLeftException(String message) {
        super(message);
    }
}

class UsageBasedPass extends Pass{
    Integer ridesRemaining;

    protected UsageBasedPass(String id, String ownerName, LocalDate createdOn, Integer InitialRides) {
        super(id, ownerName, createdOn);
        if (InitialRides < 0) { 
            throw new IllegalArgumentException("Saldo awal tidak boleh minus");
        }
        this.ridesRemaining = InitialRides;
    }

    public final void ride() throws NoRidesLeftException {
        if (this.ridesRemaining == 0) {
            throw new NoRidesLeftException("Maaf, kuota perjalanan Anda sudah habis!");
        }
        this.ridesRemaining--;
    }
}   

class PayPerRidePass extends UsageBasedPass{
    protected long initialBalanceInCents;

    public PayPerRidePass(String id, String ownerName, LocalDate createdOn, long initialBalanceInCents) {
        super(id, ownerName, createdOn, (int)(initialBalanceInCents / 250));
        this.initialBalanceInCents = initialBalanceInCents;
    }

    @Override
    protected long basePriceInCents() {
        return this.initialBalanceInCents;
    }

    @Override
    protected long penaltyInCents() {
        if (this.initialBalanceInCents < 1000) {
            return 300; 
        }
        return 0;
    }

    @Override
    public Pass renew(LocalDate renewalDate) {
        int newRenewalCount = this.renewalCount + 1;
        String newId = this.id + "-R" + newRenewalCount;

        long currentBalance = this.ridesRemaining * 250L;
        long newBalance = currentBalance + 5000;

        PayPerRidePass newPass = new PayPerRidePass(newId, this.ownerName, renewalDate, newBalance);
        newPass.renewalCount = newRenewalCount;
        
        return newPass;
    }
}

class TouristRidePack extends UsageBasedPass {
    
    private boolean hasEarlyRenewalPenalty;

    public TouristRidePack(String id, String ownerName, LocalDate createdOn) {
        super(id, ownerName, createdOn, 10); 
        this.hasEarlyRenewalPenalty = false;
    }

    protected TouristRidePack(String id, String ownerName, LocalDate createdOn, boolean applyPenalty) {
        super(id, ownerName, createdOn, 10); 
        this.hasEarlyRenewalPenalty = applyPenalty;
    }

    @Override
    protected long basePriceInCents() {
        return 18000; 
    }

    @Override
    protected long discountInCents(long base) {
        DayOfWeek day = this.createdOn.getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            return 2000;
        }
        return 0;
    }

    @Override
    protected long penaltyInCents() {
        if (this.hasEarlyRenewalPenalty) {
            return 5000;
        }
        return 0;
    }

    @Override
    public Pass renew(LocalDate renewalDate) {
        int newRenewalCount = this.renewalCount + 1;
        String newId = this.id + "-R" + newRenewalCount;
        boolean applyPenalty = (this.ridesRemaining > 0);

        TouristRidePack newPass = new TouristRidePack(newId, this.ownerName, renewalDate, applyPenalty);
        newPass.renewalCount = newRenewalCount;
        
        return newPass;
    }
}
