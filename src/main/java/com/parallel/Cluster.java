package com.parallel;

import java.util.ArrayList;
import java.util.List;



public class Cluster {

    private Point centroid;
    private final List<Point> points;


    public Cluster(Point centroid){
        this.centroid = centroid;
        this.points = new ArrayList<>();
    }


    public Point getCentroid(){
        return centroid;
    }
    

    public void setCentroid(Point centroid){
        this.centroid = centroid;
    }


    public void addPoint(Point point){
        points.add(point);
    }


    public void clearPoints(){
        points.clear();
    }


    public int size(){
        return points.size();
    }


    public Point calculateMean(){
        if(points.isEmpty()){
            return centroid;
        }

        double sumX = 0.0;
        double sumY = 0.0;

        for( Point point: points ){
            sumX += point.getX();
            sumY += point.getY();
        }

        double meanX = sumX / points.size();
        double meanY = sumY / points.size();

        return new Point(meanX,meanY);
    }
}
