import java.util.Scanner;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

//Attempting a Compound interest Calulator using java only

//Formula: A = P(1 + r/n) ^ (nt)

public class CompoundInterestCalculator{
    //setup scanner for user input
    private Scanner scanner;

    //NumberFormat creates well structured numbers
    private NumberFormat currencyFormatter;
    private NumberFormat percentFormatter;

    //Creating constructors for when the program starts
    public CompoundInterestCalculator(){
        this.scanner = new Scanner(System.in);

        //create formatters for US currency
        this.currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        this.percentFormatter = NumberFormat.getPercentInstance();

        //show 2 decimal places for percentage 
        this.percentFormatter.setMinimumFractionDigits(2);
    }

    public static void main(String[] args){
        //Create calculator object and start it
        CompoundInterestCalculator calculator = new CompoundInterestCalculator();
        calculator.run();
    }

    //Main loop to keep calculating until user quits
    public void run(){
        printWelcome();

        boolean keepCalculating = true;

        while (keepCalculating){
            //get all inputs from user
            BigDecimal principal = getPrincipal(); //Starting Money
            BigDecimal annualRate = getAnnualInterestRate(); //Interest rate(%)
            int timesPerYear = getCompoundingFrequency(); //how often it compounds
            int years = getYears();

            //Do the math
            CalculationResult result = calculateCompoundInterest(
                principal, annualRate, timesPerYear, years
            );

            //Show the results
            displayResults(result);

            //Ask if they want to do another calculation
            keepCalculating = askToContinue();
        }

        System.out.println("\nThanks for using the calculator, happy investing");
        scanner.close();
    }

    //create input methods to get data from user
    private BigDecimal getPrincipal(){
        System.out.print("\nEnter starting amount(principal) [e.g 1000.00]: $");

        while(true){
            try{
                //Read the line and convert to BigDecimal
                String input = scanner.nextLine();
                BigDecimal amount = new BigDecimal(input);

                //Ensure it's positive
                if(amount.compareTo(BigDecimal.ZERO) > 0){
                    return amount;
                } else{
                    System.out.print("Please enter a positive number: $");
                }
            } catch(NumberFormatException e) {
                //if user types "abc" instead catch the error
                System.out.print("Invalid number! Try again: $");
            }
        }
    }

    //Get the annual interest rate from the user 
    //e.g 5.5 means 5.5%

    private BigDecimal getAnnualInterestRate(){
        System.out.print("Enter annual interest rate[e.g. 5.5 for 5.5%]: ");

        while(true){
            try{
                String input = scanner.nextLine();
                BigDecimal rate = new BigDecimal(input);

                //Rate should be positive but reasonable (less than 100%)
                if (rate.compareTo(BigDecimal.ZERO) > 0 && rate.compareTo(new BigDecimal("100")) <= 0){
                    return rate;
                }else{
                    System.out.print("Please enter a rate between 0 and 100");
                }
            } catch (NumberFormatException e){
                System.out.print("Invalid number? Try again: ");
            }
        }
    }

    //Ask how many times per year the interest compounds
    private int getCompoundingFrequency(){
        System.out.println("\nCompunding frequency:");
        System.out.println("1 - Anually(once per year)");
        System.out.println("4 - Quarterly(4 times per year)");
        System.out.println("12 - Monthly(12 times per year)");
        System.out.println("365 - Daily(365 times per year)");
        System.out.println("Enter choice(1, 4, 12, or, 365): ");

        while(true){
            try{
                int frequency = Integer.parseInt(scanner.nextLine());

                //Check if it's one of the valid options
                if(frequency == 1 || frequency == 4 || frequency == 12 || frequency == 365){
                    return frequency;
                } else {
                    System.out.print("Please enter 1, 4, 12, or 365: ");
                }
            } catch(NumberFormatException e){
                System.out.print("Invalid number! Try again: ");
            }
        }
    }

    //Get the number of years for the investment
    private int getYears(){
        System.out.print("Enter number of years to invest: ");

        while(true){
            try{
                int years = Integer.parseInt(scanner.nextLine());
                if(years > 0 && years <= 100){
                    return years;
                } else{
                    System.out.print("Please enter a number between 1 and 100");
                }
            } catch(NumberFormatException e){
                System.out.print("Invalid number! Try again: ");
            }
        }
    }

    //Compound interest formula
    /**
     * Where:
     * A = Final Amount
     * P = Principal (starting money)
     * r = Annual interest rate (as decimal, e.g., 0.05 for 5%)
     * n = Number of times interest is compounded per year
     * t = Number of years
     */

    private CalculationResult calculateCompoundInterest(
        BigDecimal principal,
        BigDecimal annualRate,
        int timesPerYear,
        int years) {
            //first begine by converting ercentage to decimal (5.5% becomes 0.055)
            //Divide by 100
            BigDecimal rateAsDecimal = annualRate.divide(
                new BigDecimal("100"), 10, RoundingMode.HALF_UP
            );

            //step 2: Calculate (1 + r/n)
            //This is interest rate per compounding period
            BigDecimal one = new BigDecimal("1");
            BigDecimal ratePerPeriod = rateAsDecimal.divide(
                new BigDecimal(timesPerYear), 10, RoundingMode.HALF_UP
            );
            BigDecimal base = one.add(ratePerPeriod); // (1 + r/n)

            //Calculate the exponent(nt) - total number of compounding periods

            int totalPeriods = timesPerYear * years;

            //step 4: Calculate (1 + r/n)^(nt)
            BigDecimal compoundFactor = base.pow(totalPeriods);

            //step 5: Multiply by principal to get final amount
            //A =  P * compoundFactor
            BigDecimal finalAmount = principal.multiply(compoundFactor);

            //step 6:Calculate interest earned (final amount - starting amount)
            BigDecimal totalInterest = finalAmount.subtract(principal);

            //Return all the data wrapped in a result object
            return new CalculationResult(
                principal, annualRate, timesPerYear, years, finalAmount, totalInterest, totalPeriods
            );

        }

        //Display results
        private void displayResults(CalculationResult result){
            System.out.println("\n" + "=".repeat(50));
            System.out.println("COMPOUND INTEREST RESULTS");
            System.out.println("=".repeat(50));

            //Display inputs
            System.out.println("Starting Amount:    " + currencyFormatter.format(result.getPrincipal()));
            System.out.println("Annual Interest:    " + percentFormatter.format(result.getRate().divide(new BigDecimal("100"))));
            System.out.println("Compounding:    " + getFrequencyName(result.getTimesPerYear()));

            System.out.println("-".repeat(50));

            //Display results
            System.out.println("Final Amount:   " + currencyFormatter.format(result.getFinalAmount()));
            System.out.println("Total Interest: " + currencyFormatter.format(result.getTotalInterest()));

            //Calculate percentage gain
            BigDecimal percentGain = result.getTotalInterest().divide(result.getPrincipal(), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));

            System.out.printf("Return on Investment: %.2f%%\n", percentGain);

            System.out.println("=".repeat(50));
        }

        //Convert number(1, 4, 12, 365) to readable text
        private String getFrequencyName(int timesPerYear)
        {
                switch(timesPerYear){
                case 1: return "Anually";
                case 4: return "Quarterly";
                case 12: return "Monthly";
                case 365: return "Daily";
                default: return timesPerYear + " times/year";
            }

        }
        
        //Part 7:Utility methods
        private void printWelcome(){
            System.out.println("╔════════════════════════════════════════╗");
            System.out.println("║    💸 COMPOUND INTEREST CALCULATOR 💸 ║");
            System.out.println("║         Created by Paul Ijeomah        ║");
            System.out.println("║  See how your money grows over time!   ║");
            System.out.println("╚════════════════════════════════════════╝");
        }

        private boolean askToContinue(){
            System.out.print("\nCalculate another? (yes / no): ");
            String response = scanner.nextLine();
            return response.equalsIgnoreCase("yes") || response.equalsIgnoreCase("y");
        }

        //Using inner class to sort through results
        //Used like a container to pass multiple values around together

        public static class CalculationResult{
            //Inputs
            private BigDecimal principal;
            private BigDecimal rate;
            private int timesPerYear;
            private int years;

            //outputs
            private BigDecimal finalAmount;
            private BigDecimal totalInterest;
            private int totalPeriods;

            //constructor to store all the values
            public CalculationResult(BigDecimal principal, BigDecimal rate, int timesPerYear, int years, BigDecimal finalAmount, BigDecimal totalInterest, int totalPeriods){
                this.principal = principal;
                this.rate = rate;
                this.timesPerYear = timesPerYear;
                this.years = years;
                this.finalAmount = finalAmount;
                this.totalInterest = totalInterest;
                this.totalPeriods = totalPeriods;
            }

            //Getters to allow reading the values
            public BigDecimal getPrincipal(){ return principal; }
            public BigDecimal getRate(){ return rate; }
            public int getTimesPerYear(){ return timesPerYear; }
            public int getYears(){ return years; }
            public BigDecimal getFinalAmount(){ return finalAmount; }
            public BigDecimal getTotalInterest(){ return totalInterest; }
            public int getTotalPeriods(){ return totalPeriods; }
        }

}

