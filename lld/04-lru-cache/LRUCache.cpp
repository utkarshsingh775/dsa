#include <bits/stdc++.h>
using namespace std;

class node{
    public:
    int key,val;
    node* prev;
    node* next;
    node(int k,int v){
        key=k;
        val=v;
    }
};

class LRUCache {
public:
    unordered_map<int,node*>mp;
    int cap;
    node* head=new node(-1,-1);
    node* tail=new node(-1,-1);
    

    LRUCache(int capacity) {
        cap=capacity;
        head->next=tail;
        tail->prev=head;
        
    }
    void addNode(node* newNode){
        node* temp=head->next;
        newNode->next=temp;
        newNode->prev=head;
        head->next=newNode;
        temp->prev=newNode;

    }
    void deleteNode(node* delNode){
        node* delprev=delNode->prev;
        node* delnext=delNode->next;
        delprev->next=delnext;
        delnext->prev=delprev;

    }

    
    int get(int k) {
        //check if it exists in the map 
        if(mp.find(k)!=mp.end()){
            node* resNode=mp[k];    //1->>store the address as in the map
            int res=resNode->val;
            mp.erase(k);            //2->>erase from the map
            deleteNode(resNode);    //3->>delete from the doubly linked list
            addNode(resNode);       //4->>add the node after head 
            mp[k]=head->next;        // 5->update in the map the new address after head->next 
            return res;

        }
        return -1;
        
    }
    
    void put(int key, int value) {
        if(mp.find(key)!=mp.end()){ // if it exists delete it formr the map
            node* existingNode=mp[key];
            mp.erase(key);
            deleteNode(existingNode);
        }
        if(mp.size()==cap){ // if the size  is equal to the capacity erase the last node before the tail and also erase the coresponding node address to the given keuy value
            mp.erase(tail->prev->key);
            deleteNode(tail->prev);
        }
        addNode(new node(key,value)); // add after the head and also update in the map;
        mp[key]=head->next;
    }
};

// ---------- Demo: input + output (LeetCode 146 example) ----------
string order(LRUCache& c){ // list from most recent to least recent
    string s="[";
    node* cur=c.head->next;
    while(cur!=c.tail){
        s+=to_string(cur->key)+"="+to_string(cur->val);
        if(cur->next!=c.tail) s+=", ";
        cur=cur->next;
    }
    return s+"]";
}

int main(){
    LRUCache cache(2);
    cache.put(1,1);   cout<<"put(1,1)   list "<<order(cache)<<"\n";
    cache.put(2,2);   cout<<"put(2,2)   list "<<order(cache)<<"\n";
    int a=cache.get(1); cout<<"get(1)="<<a<<"   list "<<order(cache)<<"\n";
    cache.put(3,3);   cout<<"put(3,3)   list "<<order(cache)<<"   (2 evicted)\n";
    a=cache.get(2);   cout<<"get(2)="<<a<<"  list "<<order(cache)<<"\n";
    cache.put(4,4);   cout<<"put(4,4)   list "<<order(cache)<<"   (1 evicted)\n";
    a=cache.get(1);   cout<<"get(1)="<<a<<"  list "<<order(cache)<<"\n";
    a=cache.get(3);   cout<<"get(3)="<<a<<"   list "<<order(cache)<<"\n";
    a=cache.get(4);   cout<<"get(4)="<<a<<"   list "<<order(cache)<<"\n";
    return 0;
}
