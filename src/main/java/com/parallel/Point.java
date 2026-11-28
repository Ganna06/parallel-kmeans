package com.parallel;


public class Point {
    private final double x;
    private final double y;
    
    public Point(double x, double y){

        if(!Double.isFinite(x) || !Double.isFinite(y)){
            throw new IllegalArgumentException(
                "Point coordinates must be finite numbers!"
            );
        }
        this.x = x;
        this.y = y;
    }


    public double getX(){
        return x;
    }


    public double getY(){
        return y;
    }


    public double distanceSquared(Point otherPoint){
        double dx = this.x - otherPoint.x;
        double dy = this.y - otherPoint.y;

        return dx*dx + dy*dy;
    }

    @Override 
    public boolean equals(Object obj){
        if(this == obj){
            return true;
        }

        if(!(obj instanceof Point)){
            return false;
        }

        Point otherPoint = (Point) obj;

        return this.x == otherPoint.x && this.y == otherPoint.y;
    }


    @Override
    public int hashCode() {

        int result = Double.hashCode(x == 0.0 ? 0.0 : x);

        result = 31 * result
            + Double.hashCode(y == 0.0 ? 0.0 : y);

    return result;
}

}