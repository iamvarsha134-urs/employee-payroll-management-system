package payroll;

public class PayrollCalculator {

    private static final double HRA_RATE = 0.20;
    private static final double DA_RATE = 0.10;
    private static final double CONVEYANCE = 1600;

    private static final double PF_RATE = 0.12;
    private static final double PROFESSIONAL_TAX = 200;

    public static Payroll calculate(Employee e, String payMonth) {

        Payroll p = new Payroll();

        p.empId = e.getEmpId();
        p.empName = e.getName();
        p.payMonth = payMonth;

        p.basic = e.getBasicSalary();

        p.hra = round(p.basic * HRA_RATE);
        p.da = round(p.basic * DA_RATE);
        p.conveyance = CONVEYANCE;

        p.gross = round(p.basic + p.hra + p.da + p.conveyance);

        p.pf = round(p.basic * PF_RATE);
        p.incomeTax = round(monthlyIncomeTax(p.gross));
        p.professionalTax = PROFESSIONAL_TAX;

        p.totalDeductions = round(
                p.pf + p.incomeTax + p.professionalTax);

        p.netSalary = round(p.gross - p.totalDeductions);

        return p;
    }

    private static double monthlyIncomeTax(double monthlyGross) {

        double annual = monthlyGross * 12;
        double tax;

        if (annual <= 300000) {
            tax = 0;
        } else if (annual <= 600000) {
            tax = (annual - 300000) * 0.05;
        } else {
            tax = 15000 + (annual - 600000) * 0.10;
        }

        return tax / 12;
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}