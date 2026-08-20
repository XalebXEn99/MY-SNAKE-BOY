import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import za.ac.wits.snake.DevelopmentAgent;
import za.ac.wits.snake.utils.Point;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;


public class MyAgent extends DevelopmentAgent {

    private int showmethewayboss = -1;
    private int numSnakes;
    private int width = 50; 
    private int height = 50;
    private Point myHead;
    private Point[] apples;
    private List<Point> obstacles = new ArrayList<>();
    private List<Point> SnakeBody = new ArrayList<>();
    private List<Point> zombies = new ArrayList<>();

    public static void main(String args[]) {
        MyAgent agent = new MyAgent();
        MyAgent.start(agent, args);
    }

    @Override
    public void run() {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {
            String initString = br.readLine();
            String[] temp = initString.split(" ");
            numSnakes = Integer.parseInt(temp[0]);

            while (true) {
                String line = br.readLine();
                if (line.contains("Game Over")) {
                    break;
                }

                String apple1 = line;
                String[] appleCoords = apple1.split(" ");
                int appleX = Integer.parseInt(appleCoords[0]);
                int appleY = Integer.parseInt(appleCoords[1]);
                apples = new Point[]{new Point(appleX, appleY)};

                obstacles.clear();
                int nObstacles = 3;
                int obstacle = 0;
                while (obstacle < nObstacles) {
                    String obs = br.readLine();
                    String[] obsCoords = obs.split(" ");
                    addObstaclePoints(obsCoords, obstacles);
                    obstacle++;
                }                

                int nZombies = 3;
                zombies.clear();
                int zombie = 0;
                while (zombie < nZombies) {
                    String zom = br.readLine();
                    String[] zomCoords = zom.split(" ");
                    addZombiePoints(zomCoords, zombies);
                    zombie++;
                }
                

                int mySnakeNum = Integer.parseInt(br.readLine());
                int headX = 0;
                int headY = 0;
                SnakeBody.clear();
                for (int i = 0; i < numSnakes; i++) {
                    String snakeLine = br.readLine();
                    String[] snakeCoords = snakeLine.split(" ");
                    if (i == mySnakeNum) {
                        String[] headCoords = snakeCoords[3].split(",");
                        headX = Integer.parseInt(headCoords[0]);
                        headY = Integer.parseInt(headCoords[1]);
                        addSnakeBody(snakeCoords, SnakeBody);
                    } else {
                        addSnakeBody(snakeCoords, obstacles);
                    }
                }

                myHead = new Point(headX, headY);
                int move = FindIdealMove(headX, headY, appleX, appleY, showmethewayboss);
                showmethewayboss = move; 
                System.out.println(move);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void addObstaclePoints(String[] coords, List<Point> list) {
        for (int j = 0; j < coords.length - 1; j++) {
            String[] startCoords = coords[j].split(",");
            String[] endCoords = coords[j + 1].split(",");
            int startX = Integer.parseInt(startCoords[0]);
            int startY = Integer.parseInt(startCoords[1]);
            int endX = Integer.parseInt(endCoords[0]);
            int endY = Integer.parseInt(endCoords[1]);

            if (startX == endX) {
                int minY = Math.min(startY, endY);
                int maxY = Math.max(startY, endY);
                for (int y = minY; y <= maxY; y++) {
                    list.add(new Point(startX, y));
                }
            } else if (startY == endY) {
                int minX = Math.min(startX, endX);
                int maxX = Math.max(startX, endX);
                for (int x = minX; x <= maxX; x++) {
                    list.add(new Point(x, startY));
                }
            }
        }
    }
    private void addZombiePoints(String[] coords, List<Point> list) {
        for (int j = 0; j < coords.length - 1; j++) {
            String[] startCoords = coords[j].split(",");
            String[] endCoords = coords[j + 1].split(",");
            int startX = Integer.parseInt(startCoords[0]);
            int startY = Integer.parseInt(startCoords[1]);
            int endX = Integer.parseInt(endCoords[0]);
            int endY = Integer.parseInt(endCoords[1]);
    
            if (startX == endX) {
                int minY = Math.min(startY, endY);
                int maxY = Math.max(startY, endY);
                for (int y = minY; y <= maxY; y++) {
                    list.add(new Point(startX, y));
                }
            } else if (startY == endY) {
                int minX = Math.min(startX, endX);
                int maxX = Math.max(startX, endX);
                for (int x = minX; x <= maxX; x++) {
                    list.add(new Point(x, startY));
                }
            }
        }
    
    
        if (coords.length > 0) {
            String[] headCoords = coords[0].split(",");
            int headX = Integer.parseInt(headCoords[0]);
            int headY = Integer.parseInt(headCoords[1]);
    
            //Avoid that zombie like hell
            list.add(new Point(headX + 1, headY));
            list.add(new Point(headX - 1, headY));
            list.add(new Point(headX, headY + 1));
            list.add(new Point(headX, headY - 1));
        }
    }
    

    private void addSnakeBody(String[] snakeCoords, List<Point> list) {
        for (int j = 3; j < snakeCoords.length - 1; j++) {
            String[] startCoords = snakeCoords[j].split(",");
            String[] endCoords = snakeCoords[j + 1].split(",");
            int startX = Integer.parseInt(startCoords[0]);
            int startY = Integer.parseInt(startCoords[1]);
            int endX = Integer.parseInt(endCoords[0]);
            int endY = Integer.parseInt(endCoords[1]);

            if (startX == endX) {
                int minY = Math.min(startY, endY);
                int maxY = Math.max(startY, endY);
                for (int y = minY; y <= maxY; y++) {
                    list.add(new Point(startX, y));
                }
            } else if (startY == endY) {
                int minX = Math.min(startX, endX);
                int maxX = Math.max(startX, endX);
                for (int x = minX; x <= maxX; x++) {
                    list.add(new Point(x, startY));
                }
            }
        }
    }

    public int FindIdealMove(int headX, int headY, int appleX, int appleY, int checkway) {
        Point head = new Point(headX, headY);
        Point apple = new Point(appleX, appleY);
    
        Integer boundaryMove = CheckEdges(head, apple, checkway);
        if (boundaryMove != null) {
            return boundaryMove;
        }
    
        Point bestMove = Abyeol(head, apple, checkway);
        if (bestMove == null) {
            bestMove = fallbackMove(head, apple, checkway);
        }
        
        if ((checkway == 2 && maps(head, bestMove) == 3) || 
            (checkway == 3 && maps(head, bestMove) == 2) || 
            (checkway == 0 && maps(head, bestMove) == 1) || 
            (checkway == 1 && maps(head, bestMove) == 0)) {
            
            for (Point move : getValidNeighbours(head, checkway)) {
                int direction = maps(head, move);
                if ((checkway == 2 || checkway == 3) && (direction == 0 || direction == 1)) {
                    return direction;
                } else if ((checkway == 0 || checkway == 1) && (direction == 2 || direction == 3)) {
                    return direction;
                }
            }
        }
    
        return maps(head, bestMove);
    }
    
    private Integer CheckEdges(Point kop, Point apple, int whichway) {
        int minX = 0, maxX = width - 1;
        int minY = 0, maxY = height - 1;
    
        if (kop.x <= minX && whichway == 2) return (apple.y > kop.y) ? 1 : 0; 
        if (kop.x >= maxX && whichway == 3) return (apple.y < kop.y) ? 0 : 1; 
        if (kop.y <= minY && whichway == 0) return (apple.x < kop.x) ? 2 : 3; 
        if (kop.y >= maxY && whichway == 1) return (apple.x > kop.x) ? 3 : 2; 
    
        if (kop.x == minX && kop.y == minY) return (whichway == 2) ? 1 : 3; 
        if (kop.x == minX && kop.y == maxY) return (whichway == 2) ? 0 : 3; 
        if (kop.x == maxX && kop.y == minY) return (whichway == 3) ? 1 : 2; 
        if (kop.x == maxX && kop.y == maxY) return (whichway == 3) ? 0 : 2; 
    
        return null; 
    }
    
    
    private Point Abyeol(Point start, Point goal, int currentDirection) {
        PriorityQueue<Nade> openSet = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
        Map<Point, Nade> allNodes = new HashMap<>();
    
        Nade startNode = new Nade(start, null, 0, BIDistance(start, goal));
        openSet.add(startNode);
        allNodes.put(start, startNode);
    
        while (!openSet.isEmpty()) {
            Nade current = openSet.poll();
    
            if (current.point.equals(goal)) {
                return remakeroute(current);
            }

            for (Point neighbor : getValidNeighbours(current.point, currentDirection)) {
                if (!isValidMove(neighbor)) continue;
    
                int tentativeG = current.g + 1;
                Nade neighborNode = allNodes.getOrDefault(neighbor, new Nade(neighbor));
    
                if (tentativeG < neighborNode.g) {
                    neighborNode.cameFrom = current;
                    neighborNode.g = tentativeG;
                    neighborNode.f = neighborNode.g + BIDistance(neighbor, goal);
    
                    if (!openSet.contains(neighborNode)) {
                        openSet.add(neighborNode);
                    }
                    allNodes.put(neighbor, neighborNode);
                }
            }
        }
        return null; 
    }
    
    private Point remakeroute(Nade node) {
        while (node.cameFrom != null && node.cameFrom.cameFrom != null) {
            node = node.cameFrom;
        }
        return node.point;
    }
    
    private Point fallbackMove(Point head, Point apple, int currentDirection) {
        Point[] possibleMoves = getValidNeighbours(head, currentDirection);
        List<Point> validMoves = new ArrayList<>();
    
        for (Point move : possibleMoves) {
            if (isValidMove(move)) {
                validMoves.add(move);
            }
        }
    
        if (validMoves.isEmpty()) {
            return head;
        }
    
        Point bestMove = null;
        int minDistance = Integer.MAX_VALUE;
        for (Point move : validMoves) {
            int distance = BIDistance(move, apple);
            if (distance < minDistance) {
                minDistance = distance;
                bestMove = move;
            }
        }
    
        return bestMove;
    }
    
    private Point[] getValidNeighbours(Point p, int currentDirection) {
        List<Point> neighbours = new ArrayList<>();
        if (currentDirection != 1) neighbours.add(new Point(p.x, p.y - 1)); 
        if (currentDirection != 0) neighbours.add(new Point(p.x, p.y + 1)); 
        if (currentDirection != 3) neighbours.add(new Point(p.x - 1, p.y)); 
        if (currentDirection != 2) neighbours.add(new Point(p.x + 1, p.y));
        return neighbours.toArray(new Point[0]);
    }
    
    private boolean isValidMove(Point p) {
        return isWithinBounds(p) && !isZombie(p) && !isObstacle(p) && !isSelfCollision(p);
    }
    
    private boolean isWithinBounds(Point p) {
        return p.x >= 0 && p.x < width && p.y >= 0 && p.y < height;
    }
    
    private boolean isObstacle(Point p) {
        return obstacles.contains(p);
    }
    private boolean isZombie(Point p) {
        return zombies.contains(p);
    }
    
    private boolean isSelfCollision(Point p) {
        return SnakeBody.contains(p);
    }
    
    private int maps(Point from, Point to) {
        if (to.x > from.x) return 3; 
        if (to.x < from.x) return 2; 
        if (to.y > from.y) return 1;
        return 0;
    }
    
    private int BIDistance(Point p1, Point p2) {
        return Math.abs(p1.x - p2.x) + Math.abs(p1.y - p2.y);
    }
    
    private static class Nade {
        Point point;
        Nade cameFrom;
        int g;
        int f;
    
        Nade(Point point) {
            this.point = point;
            this.g = Integer.MAX_VALUE;
            this.f = Integer.MAX_VALUE;
        }
    
        Nade(Point point, Nade cameFrom, int g, int f) {
            this.point = point;
            this.cameFrom = cameFrom;
            this.g = g;
            this.f = f;
        }
    }
}    